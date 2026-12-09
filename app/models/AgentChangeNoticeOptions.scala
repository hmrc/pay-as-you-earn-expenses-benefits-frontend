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
                value1: AgentChangeNoticeOptions.Choices,
                value2: AgentChangeNoticeOptions.Choices,
                value3: AgentChangeNoticeOptions.Choices,
                value4: AgentChangeNoticeOptions.Choices
              )

object AgentChangeNoticeOptions extends Enumerable.Implicits {

  sealed trait Choices
  
  case object Option1 extends WithName("option1") with Choices
  case object Option2 extends WithName("option2") with Choices
  case object Option3 extends WithName("option3") with Choices

  val values: Seq[Choices] = Seq(
    Option1, Option2, Option3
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
