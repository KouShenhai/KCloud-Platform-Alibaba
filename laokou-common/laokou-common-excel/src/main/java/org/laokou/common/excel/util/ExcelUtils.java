/*
 * Copyright (c) 2022-2026 KCloud-Platform-IoT Author or Authors. All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package org.laokou.common.excel.util;

import com.google.common.collect.Lists;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.common.util.ListUtils;
import org.apache.fesod.sheet.ExcelWriter;
import org.apache.fesod.sheet.FesodSheet;
import org.apache.fesod.sheet.context.AnalysisContext;
import org.apache.fesod.sheet.read.builder.ExcelReaderBuilder;
import org.apache.fesod.sheet.read.listener.ReadListener;
import org.apache.fesod.sheet.write.metadata.WriteSheet;
import org.laokou.common.core.util.CollectionExtUtils;
import org.laokou.common.core.util.ThreadUtils;
import org.laokou.common.excel.validator.ExcelValidator;
import org.laokou.common.i18n.common.constant.DateConstants;
import org.laokou.common.i18n.common.constant.StringConstants;
import org.laokou.common.i18n.common.exception.BizException;
import org.laokou.common.i18n.common.exception.SystemException;
import org.laokou.common.i18n.dto.PageQuery;
import org.laokou.common.i18n.util.InstantUtils;
import org.laokou.common.i18n.util.ObjectUtils;
import org.laokou.common.i18n.util.StringExtUtils;
import org.laokou.common.i18n.util.ValidatorUtils;
import org.laokou.common.mybatisplus.mapper.BaseDO;
import org.laokou.common.mybatisplus.mapper.CrudMapper;
import org.laokou.common.mybatisplus.util.MybatisUtils;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.function.BiConsumer;

/**
 * Excel工具类.
 *
 * @author laokou
 */
@Slf4j
public final class ExcelUtils {

	private static final int BATCH_SIZE = 100000;

	private static final int PARTITION_SIZE = 10000;

	private static final int DEFAULT_SIZE = 1000000;

	private ExcelUtils() {
	}

	public static <MAPPER extends CrudMapper<?, ?, DO>, EXCEL, DO> void doImport(String sheetName, Class<EXCEL> excel,
			ExcelConvertor<DO, EXCEL> convert, InputStream inputStream, Class<MAPPER> clazz,
			BiConsumer<MAPPER, DO> consumer, MybatisUtils mybatisUtils, Class<?>... groups) {
		doImport(sheetName, excel, convert, inputStream, clazz, consumer, mybatisUtils, null, groups);
	}

	public static <MAPPER extends CrudMapper<?, ?, DO>, EXCEL, DO> void doImport(String sheetName, Class<EXCEL> excel,
			ExcelConvertor<DO, EXCEL> convert, InputStream inputStream, Class<MAPPER> clazz,
			BiConsumer<MAPPER, DO> consumer, MybatisUtils mybatisUtils, ExcelValidator<EXCEL> validator,
			Class<?>... groups) {
		ExcelReaderBuilder builder = FesodSheet.read(inputStream, excel,
				new DataListener<>(clazz, consumer, mybatisUtils, convert, validator, groups));
		if (StringExtUtils.isNotEmpty(sheetName)) {
			builder.sheet(sheetName).doRead();
		}
		else {
			builder.doReadAll();
		}
	}

	public static <EXCEL, DO extends BaseDO> void doExport(String fileName, String sheetName,
			HttpServletResponse response, PageQuery pageQuery, CrudMapper<Long, Integer, DO> crudMapper,
			Class<EXCEL> clazz, ExcelConvertor<DO, EXCEL> convertor, ExecutorService virtualTaskExecutor)
			throws IOException {
		doExport(fileName, sheetName, BATCH_SIZE, response, pageQuery, crudMapper, clazz, convertor,
				virtualTaskExecutor);
	}

	public static <EXCEL, DO extends BaseDO> void doExport(String fileName, String sheetName, int size,
			HttpServletResponse response, PageQuery pageQuery, CrudMapper<Long, Integer, DO> crudMapper,
			Class<EXCEL> clazz, ExcelConvertor<DO, EXCEL> convertor, ExecutorService virtualTaskExecutor)
			throws IOException {
		// 设置请求头
		setHeader(fileName, response);
		// 写入数据
		try (ServletOutputStream outputStream = response.getOutputStream()) {
			doExport(sheetName, size, outputStream, pageQuery, crudMapper, clazz, convertor, virtualTaskExecutor);
		}
	}

	public static <EXCEL, DO extends BaseDO> void doExport(String sheetName, int size, OutputStream out,
			PageQuery pageQuery, CrudMapper<Long, Integer, DO> crudMapper, Class<EXCEL> clazz,
			ExcelConvertor<DO, EXCEL> convertor, ExecutorService virtualTaskExecutor) {
		if (crudMapper.selectObjectCount(pageQuery) > 0) {
			try (ExcelWriter excelWriter = FesodSheet.write(out, clazz).build()) {
				// https://idev.cn/fastexcel/zh-CN/docs/write/write_hard
				List<DO> list = Collections.synchronizedList(new ArrayList<>(size));
				// 设置sheet页
				WriteSheet writeSheet = FesodSheet.writerSheet(sheetName).head(clazz).build();
				crudMapper.selectObjectListHandler(pageQuery, resultContext -> {
					list.add(resultContext.getResultObject());
					if (list.size() % size == 0) {
						try {
							// 分组
							List<List<DO>> partition = Lists.partition(list, PARTITION_SIZE);
							List<Callable<Boolean>> futures = partition.stream().map(item -> (Callable<Boolean>) () -> {
								// 写数据
								excelWriter.write(convertor.toExcels(item), writeSheet);
								return true;
							}).toList();
							virtualTaskExecutor.invokeAll(futures);
						}
						catch (Exception e) {
							Thread.currentThread().interrupt();
							log.error("Excel导出失败，错误信息：{}", e.getMessage(), e);
							throw new SystemException("S_Excel_ExportFailed", e.getMessage(), e);
						}
						finally {
							list.clear();
						}
					}
				});
				if (list.size() % size != 0) {
					// 写数据
					excelWriter.write(convertor.toExcels(list), writeSheet);
					list.clear();
				}
				// 刷新数据
				excelWriter.finish();
			}
		}
	}

	private static void setHeader(String fileName, HttpServletResponse response) {
		fileName = fileName + "_导出全部_"
				+ InstantUtils.format(InstantUtils.now(), ZoneId.of("Asia/Shanghai"), DateConstants.YYYYMMDDHHMMSS)
				+ ".xlsx";
		response.setCharacterEncoding(StandardCharsets.UTF_8.name());
		response.setContentType("application/vnd.ms-excel;charset=UTF-8");
		response.setHeader("Content-disposition",
				"attachment;filename=" + URLEncoder.encode(fileName, StandardCharsets.UTF_8));
		response.addHeader("Access-Control-Expose-Headers", "Content-disposition");
	}

	public interface ExcelConvertor<DO, EXCEL> {

		List<EXCEL> toExcels(List<DO> list);

		DO toDataObject(EXCEL excel);

	}

	private static class DataListener<MAPPER extends CrudMapper<?, ?, DO>, DO, EXCEL> implements ReadListener<EXCEL> {

		/**
		 * Temporary storage of data.
		 */
		private final List<DO> dataList;

		/**
		 * 错误信息.
		 */
		private final List<String> errors;

		private final MybatisUtils mybatisUtils;

		private final Class<MAPPER> clazz;

		private final BiConsumer<MAPPER, DO> consumer;

		private final ExcelConvertor<DO, EXCEL> convertor;

		private final ExcelValidator<EXCEL> validator;

		private final Class<?>[] groups;

		DataListener(Class<MAPPER> clazz, BiConsumer<MAPPER, DO> consumer, MybatisUtils mybatisUtils,
				ExcelConvertor<DO, EXCEL> convertor, ExcelValidator<EXCEL> validator, Class<?>[] groups) {
			this.clazz = clazz;
			this.validator = validator;
			this.errors = new ArrayList<>();
			this.dataList = ListUtils.newArrayListWithExpectedSize(DEFAULT_SIZE);
			this.mybatisUtils = mybatisUtils;
			this.consumer = consumer;
			this.convertor = convertor;
			this.groups = groups;
		}

		@Override
		public void invoke(EXCEL excel, AnalysisContext context) {
			int currentRowNum = context.readRowHolder().getRowIndex() + 1;
			// 校验数据
			Set<String> validates;
			if (ObjectUtils.isNotNull(validator)) {
				validates = validator.validate(excel);
			}
			else {
				validates = ValidatorUtils.validate(excel, groups);
			}
			if (CollectionExtUtils.isNotEmpty(validates)) {
				errors.add(getTemplate(currentRowNum,
						StringUtils.collectionToDelimitedString(validates, StringConstants.DROP)));
			}
			else {
				dataList.add(convertor.toDataObject(excel));
			}
		}

		@Override
		public void onException(Exception e, AnalysisContext context) {
			log.error("Excel导入失败，错误信息：{}", e.getMessage());
			throw new SystemException("S_Excel_ImportFailed", "Excel导入失败，系统繁忙", e);
		}

		@Override
		public void doAfterAllAnalysed(AnalysisContext context) {
			// log.info("完成数据解析");
			if (CollectionExtUtils.isNotEmpty(errors)) {
				dataList.clear();
				throw new BizException("B_Excel_ImportFailed", "Excel导入失败", errors);
			}
			if (CollectionExtUtils.isNotEmpty(dataList)) {
				try (ExecutorService virtualTaskExecutor = ThreadUtils.newVirtualTaskExecutor()) {
					mybatisUtils.batch(dataList, 50000, 180, clazz, consumer, virtualTaskExecutor);
					// 清除数据
					dataList.clear();
				}
			}
		}

		private String getTemplate(int num, String msg) {
			return String.format("第%s行，%s", num, msg);
		}

	}

}
