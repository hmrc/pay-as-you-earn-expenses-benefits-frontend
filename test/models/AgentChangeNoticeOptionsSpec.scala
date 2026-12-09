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

import org.scalacheck.Arbitrary.arbitrary
import org.scalacheck.Gen
import org.scalatestplus.scalacheck.ScalaCheckPropertyChecks
import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers
import org.scalatest.OptionValues
import play.api.libs.json.{JsError, JsString, Json}

class AgentChangeNoticeOptionsSpec extends AnyFreeSpec with Matchers with ScalaCheckPropertyChecks with OptionValues {


  private val genAgentChangeNoticeOptions: Gen[AgentChangeNoticeOptions] =
    for {
      value1 <- Gen.oneOf(AgentChangeNoticeOptions.values)
      value2 <- Gen.oneOf(AgentChangeNoticeOptions.values)
      value3 <- Gen.oneOf(AgentChangeNoticeOptions.values)
      value4 <- Gen.oneOf(AgentChangeNoticeOptions.values)
    } yield AgentChangeNoticeOptions(value1, value2, value3, value4)


  "AgentChangeNoticeOptions" - {

    "must deserialise valid values" in {

      forAll(genAgentChangeNoticeOptions) {
        agentChangeNoticeOptions =>

          Json.toJson(agentChangeNoticeOptions).validate[AgentChangeNoticeOptions].asOpt.value mustEqual agentChangeNoticeOptions
      }
    }

    "must fail to deserialise invalid values" in {

      val invalidValueGen = Gen.asciiStr suchThat (value => !AgentChangeNoticeOptions.values.map(_.toString).contains(value))

      forAll(invalidValueGen) {
        invalidValue =>
          val json = Json.obj(
            "value1" -> invalidValue,
            "value2" -> AgentChangeNoticeOptions.Option1.toString,
            "value3" -> AgentChangeNoticeOptions.Option1.toString,
            "value4" -> AgentChangeNoticeOptions.Option1.toString
          )

          json.validate[AgentChangeNoticeOptions].isError mustBe true
      }
    }
    "must serialise" in {
      forAll(genAgentChangeNoticeOptions) {
        agentChangeNoticeOptions =>
        Json.toJson(agentChangeNoticeOptions) mustEqual Json.obj(
          "value1" -> JsString(agentChangeNoticeOptions.value1.toString),
          "value2" -> JsString(agentChangeNoticeOptions.value2.toString),
          "value3" -> JsString(agentChangeNoticeOptions.value3.toString),
          "value4" -> JsString(agentChangeNoticeOptions.value4.toString)
        )
    }
  }
}
}
