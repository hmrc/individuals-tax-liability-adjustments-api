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

import api.models.domain.{Nino, TaxYear, TaxYearPropertyCheckSupport}
import api.models.errors.{NinoFormatError, RuleTaxYearNotSupportedError, RuleTaxYearRangeInvalidError, TaxYearFormatError}
import api.utils.UnitSpec
import cats.data.Validated.{Invalid, Valid}
import org.scalatestplus.scalacheck.ScalaCheckDrivenPropertyChecks
import v1.delete.model.request.DeleteTaxLiabilityAdjustmentsRequestData

class DeleteTaxLiabilityAdjustmentsValidatorSpec extends UnitSpec with ScalaCheckDrivenPropertyChecks with TaxYearPropertyCheckSupport {

  private val validNino = "AA123456A"

  private def validate(nino: String, taxYear: String) =
    new DeleteTaxLiabilityAdjustmentsValidator(nino, taxYear).validate

  "validator" should {
    "return request data for tax years from 2026-27 onwards" in {
      forTaxYearsFrom(TaxYear.fromMtd("2026-27")) { taxYear =>
        validate(validNino, taxYear.asMtd) shouldBe Valid(DeleteTaxLiabilityAdjustmentsRequestData(Nino(validNino), taxYear))
      }
    }

    "reject tax years before 2026-27" in {
      forTaxYearsBefore(TaxYear.fromMtd("2026-27")) { taxYear =>
        validate(validNino, taxYear.asMtd) shouldBe Invalid(Seq(RuleTaxYearNotSupportedError))
      }
    }

    "reject an invalid tax year format" in {
      validate(validNino, "NotATaxYear") shouldBe Invalid(Seq(TaxYearFormatError))
    }

    "reject an invalid tax year range" in {
      validate(validNino, "2020-99") shouldBe Invalid(Seq(RuleTaxYearRangeInvalidError))
    }

    "reject an invalid nino" in {
      validate("A12344A", "2026-27") shouldBe Invalid(Seq(NinoFormatError))
    }

    "accumulate nino and tax year errors" in {
      validate("A12344A", "invalid") shouldBe Invalid(Seq(NinoFormatError, TaxYearFormatError))
      validate("A12344A", "2025-26") shouldBe Invalid(Seq(NinoFormatError, RuleTaxYearNotSupportedError))
    }
  }

}
