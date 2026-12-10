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

package models

import play.api.i18n.Messages
import uk.gov.hmrc.govukfrontend.views.Aliases.Text
import uk.gov.hmrc.govukfrontend.views.viewmodels.radios.RadioItem
import play.api.libs.json._

case class AgentChangeNoticeOptions(
                p6: AgentChangeNoticeOptions.Choices,
                p6B: AgentChangeNoticeOptions.Choices,
                p9_p9B: AgentChangeNoticeOptions.Choices,
                sl1_sl2: AgentChangeNoticeOptions.Choices
              )

object AgentChangeNoticeOptions extends Enumerable.Implicits {

  sealed trait Choices
  
  case object noChange extends WithName("noChange") with Choices
  case object online extends WithName("online") with Choices
  case object byPost extends WithName("byPost") with Choices

  
  val values: Seq[Choices] = Seq(
    noChange, online, byPost
  )
  
  val defaultAnswers = AgentChangeNoticeOptions(
    p6 = AgentChangeNoticeOptions.noChange,
    p6B = AgentChangeNoticeOptions.noChange,
    p9_p9B = AgentChangeNoticeOptions.noChange,
    sl1_sl2 = AgentChangeNoticeOptions.noChange
  )
  
  def options(implicit messages: Messages): Seq[RadioItem] = values.zipWithIndex.map {
    case (value, index) =>
      RadioItem(
        content = Text(messages(s"AgentChangeNoticeOptions.${value.toString}")),
        value   = Some(value.toString),
        id      = Some(s"value_$index")
      )
  }

  implicit val enumerable: Enumerable[Choices] =
    Enumerable(values.map(v => v.toString -> v): _*)

  implicit val AgentChangeNoticeOptionsOptionFormat: Format[Choices] = new Format[Choices] {
    override def reads(json: JsValue): JsResult[Choices] =
      json match {
        case JsString(value) =>
          values.find(_.toString == value) match {
            case Some(option) => JsSuccess(option)
            case None => JsError(s"Invalid AgentChangeNoticeOptions option: $value")
          }
        case _ => JsError("Expected a string")
      }

    override def writes(option: Choices): JsValue =
      JsString(option.toString)
  }

  implicit val format: OFormat[AgentChangeNoticeOptions] = Json.format[AgentChangeNoticeOptions]
}
