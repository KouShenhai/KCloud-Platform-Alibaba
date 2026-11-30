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

package org.laokou.iot.product.model;

import lombok.Getter;
import org.laokou.common.i18n.annotation.Entity;
import org.laokou.common.i18n.common.IdGenerator;
import org.laokou.common.i18n.common.ValidateName;
import org.laokou.common.i18n.dto.AggregateRoot;
import org.laokou.common.i18n.util.InstantUtils;
import org.laokou.common.i18n.util.ObjectUtils;
import org.laokou.iot.product.model.entity.ProductE;
import org.laokou.iot.product.model.enums.OperateType;
import org.laokou.iot.product.model.validator.ProductParamValidator;
import org.springframework.beans.factory.annotation.Qualifier;

import java.io.Serial;
import java.time.Instant;

/**
 * 产品聚合根.
 *
 * @author laokou
 */
@Entity
@Getter
public class ProductA extends AggregateRoot implements ValidateName {

	@Serial
	private static final long serialVersionUID = 1L;

	private ProductE productE;

	/**
	 * 操作类型【保存/修改】.
	 */
	private OperateType operateType;

	private final transient IdGenerator idGenerator;

	private final transient ProductParamValidator saveProductParamValidator;

	private final transient ProductParamValidator modifyProductParamValidator;

	public ProductA(IdGenerator idGenerator,
			@Qualifier("saveProductParamValidator") ProductParamValidator saveProductParamValidator,
			@Qualifier("modifyProductParamValidator") ProductParamValidator modifyProductParamValidator) {
		this.idGenerator = idGenerator;
		this.saveProductParamValidator = saveProductParamValidator;
		this.modifyProductParamValidator = modifyProductParamValidator;
	}

	public ProductA create(ProductE productE) {
		this.productE = productE;
		Long primaryKey = this.productE.getId();
		super.createTime = InstantUtils.now();
		this.operateType = ObjectUtils.isNotNull(primaryKey) ? OperateType.MODIFY : OperateType.SAVE;
		super.id = ObjectUtils.isNotNull(primaryKey) ? primaryKey : idGenerator.getId();
		return this;
	}

	public void checkProductParam() {
		switch (operateType) {
			case SAVE -> saveProductParamValidator.validateProduct(this);
			case MODIFY -> modifyProductParamValidator.validateProduct(this);
			default -> throw new UnsupportedOperationException("Unsupported operation type");
		}
	}

	public boolean isModify() {
		return ObjectUtils.equals(OperateType.MODIFY, this.operateType);
	}

	public boolean isSave() {
		return ObjectUtils.equals(OperateType.SAVE, this.operateType);
	}

	public Instant getCreateTime() {
		return isSave() ? super.createTime : null;
	}

	@Override
	public String getValidateName() {
		return "Product";
	}

}
