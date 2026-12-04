/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package v1.delete

import api.models.domain.{Nino, TaxYear}
import api.models.errors.{NinoFormatError, TaxYearFormatError}
import api.utils.UnitSpec
import cats.data.Validated.{Invalid, Valid}
import v1.delete.model.request.DeleteTaxLiabilityAdjustmentsRequestData

class DeleteTaxLiabilityAdjustmentsValidatorFactorySpec extends UnitSpec {

  private val factory = new DeleteTaxLiabilityAdjustmentsValidatorFactory()

  "validator" should {
    "return a validator using the supplied nino and tax year" in {
      val validator = factory.validator("AA123456A", "2027-28")

      validator shouldBe a[DeleteTaxLiabilityAdjustmentsValidator]
      validator.validate shouldBe Valid(DeleteTaxLiabilityAdjustmentsRequestData(Nino("AA123456A"), TaxYear.fromMtd("2027-28")))
    }

    "return the same validator for invalid inputs" in {
      val validator = factory.validator("invalid", "invalid")

      validator shouldBe a[DeleteTaxLiabilityAdjustmentsValidator]
      validator.validate shouldBe Invalid(Seq(NinoFormatError, TaxYearFormatError))
    }
  }

}
