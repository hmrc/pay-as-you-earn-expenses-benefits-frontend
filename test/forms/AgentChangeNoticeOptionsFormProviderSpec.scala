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
    "p6" -> AgentChangeNoticeOptions.noChange.toString,
    "p6B" -> AgentChangeNoticeOptions.online.toString,
    "p9_p9B" -> AgentChangeNoticeOptions.noChange.toString,
    "sl1_sl2" -> AgentChangeNoticeOptions.byPost.toString
  )

  "AgentChangeNoticeOptionsFormProvider" - {

    "must bind all valid values" in {
      val boundForm = form.bind(validData)

      boundForm.hasErrors mustBe false
      boundForm.get mustEqual AgentChangeNoticeOptions(
        AgentChangeNoticeOptions.noChange,
        AgentChangeNoticeOptions.online,
        AgentChangeNoticeOptions.noChange,
        AgentChangeNoticeOptions.byPost
      )
    }

    "must not bind an invalid value" in {
      val boundForm = form.bind(validData.updated("p6", "invalid"))

      boundForm.hasErrors mustBe true
      boundForm.errors.exists(_.key == "p6") mustBe true
    }

    "must not bind when a value is missing" in {
      val boundForm = form.bind(validData - "p6")

      boundForm.hasErrors mustBe true
      boundForm.errors.exists(error =>
        error.key == "p6" && error.message == "AgentChangeNoticeOptions.error.required"
      ) mustBe true
    }

    "must not bind when a value is blank" in {
      val boundForm = form.bind(validData.updated("p6", ""))

      boundForm.hasErrors mustBe true
      boundForm.errors.exists(error =>
        error.key == "p6" && error.message == "AgentChangeNoticeOptions.error.required"
      ) mustBe true
    }

    "must reject the form when all four answers are No change" in {
      val allNoChange = Map(
        "p6" -> AgentChangeNoticeOptions.noChange.toString,
        "p6B" -> AgentChangeNoticeOptions.noChange.toString,
        "p9_p9B" -> AgentChangeNoticeOptions.noChange.toString,
        "sl1_sl2" -> AgentChangeNoticeOptions.noChange.toString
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