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

import javax.inject.Inject

import forms.mappings.Mappings
import play.api.data.Form
import play.api.data.Forms.mapping
import models.AgentChangeNoticeOptions

class AgentChangeNoticeOptionsFormProvider @Inject() extends Mappings {

  def apply(): Form[AgentChangeNoticeOptions] =
    Form(
      mapping(
        "p6" -> enumerable[AgentChangeNoticeOptions.Choices]("AgentChangeNoticeOptions.error.required"),
        "p6B" -> enumerable[AgentChangeNoticeOptions.Choices]("AgentChangeNoticeOptions.error.required"),
        "p9_p9B" -> enumerable[AgentChangeNoticeOptions.Choices]("AgentChangeNoticeOptions.error.required"),
        "sl1_sl2" -> enumerable[AgentChangeNoticeOptions.Choices]("AgentChangeNoticeOptions.error.required")
      )(AgentChangeNoticeOptions.apply)(data => Some(Tuple.fromProductTyped(data))).verifying("AgentChangeNoticeOptions.error.allNoChange", data =>
        Seq(data.p6, data.p6B, data.p9_p9B, data.sl1_sl2)
          .exists(_ != AgentChangeNoticeOptions.noChange)
      )
    )
}