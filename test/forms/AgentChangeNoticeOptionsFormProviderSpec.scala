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

package forms

import models.AgentChangeNoticeOptions
import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers

class AgentChangeNoticeOptionsFormProviderSpec extends AnyFreeSpec with Matchers {

  private val form = new AgentChangeNoticeOptionsFormProvider()()

  private val validData = Map(
    "value1" -> AgentChangeNoticeOptions.Option1.toString,
    "value2" -> AgentChangeNoticeOptions.Option2.toString,
    "value3" -> AgentChangeNoticeOptions.Option1.toString,
    "value4" -> AgentChangeNoticeOptions.Option3.toString
  )

  "AgentChangeNoticeOptionsFormProvider" - {

    "must bind all valid values" in {
      val boundForm = form.bind(validData)

      boundForm.hasErrors mustBe false
      boundForm.get mustEqual AgentChangeNoticeOptions(
        AgentChangeNoticeOptions.Option1,
        AgentChangeNoticeOptions.Option2,
        AgentChangeNoticeOptions.Option1,
        AgentChangeNoticeOptions.Option3
      )
    }

    "must not bind an invalid value" in {
      val boundForm = form.bind(validData.updated("value1", "invalid"))

      boundForm.hasErrors mustBe true
      boundForm.errors.exists(_.key == "value1") mustBe true
    }

    "must not bind when a value is missing" in {
      val boundForm = form.bind(validData - "value1")

      boundForm.hasErrors mustBe true
      boundForm.errors.exists(error =>
        error.key == "value1" && error.message == "AgentChangeNoticeOptions.error.required"
      ) mustBe true
    }

    "must not bind when a value is blank" in {
      val boundForm = form.bind(validData.updated("value1", ""))

      boundForm.hasErrors mustBe true
      boundForm.errors.exists(error =>
        error.key == "value1" && error.message == "AgentChangeNoticeOptions.error.required"
      ) mustBe true
    }

    "must reject the form when all four answers are No change" in {
      val allNoChange = Map(
        "value1" -> AgentChangeNoticeOptions.Option1.toString,
        "value2" -> AgentChangeNoticeOptions.Option1.toString,
        "value3" -> AgentChangeNoticeOptions.Option1.toString,
        "value4" -> AgentChangeNoticeOptions.Option1.toString
      )

      val boundForm = form.bind(allNoChange)

      boundForm.hasErrors mustBe true
      boundForm.errors.exists(_.message == "AgentChangeNoticeOptions.error.allNoChange") mustBe true
    }

    "must accept the form when at least one answer is not No change" in {
      val boundForm = form.bind(validData)

      boundForm.hasErrors mustBe false
    }
  }
}