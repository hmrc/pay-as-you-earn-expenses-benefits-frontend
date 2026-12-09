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
        "value1" -> enumerable[AgentChangeNoticeOptions.Choices]("AgentChangeNoticeOptions.error.required"),
        "value2" -> enumerable[AgentChangeNoticeOptions.Choices]("AgentChangeNoticeOptions.error.required"),
        "value3" -> enumerable[AgentChangeNoticeOptions.Choices]("AgentChangeNoticeOptions.error.required"),
        "value4" -> enumerable[AgentChangeNoticeOptions.Choices]("AgentChangeNoticeOptions.error.required")
      )(AgentChangeNoticeOptions.apply)(data => Some(Tuple.fromProductTyped(data))).verifying("AgentChangeNoticeOptions.error.allNoChange", data =>
        Seq(data.value1, data.value2, data.value3, data.value4)
          .exists(_ != AgentChangeNoticeOptions.Option1)
      )
    )
}