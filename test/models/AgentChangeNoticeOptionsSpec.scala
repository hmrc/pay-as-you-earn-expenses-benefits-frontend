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
      p6 <- Gen.oneOf(AgentChangeNoticeOptions.values)
      p6B <- Gen.oneOf(AgentChangeNoticeOptions.values)
      p9_p9B <- Gen.oneOf(AgentChangeNoticeOptions.values)
      sl1_sl2 <- Gen.oneOf(AgentChangeNoticeOptions.values)
    } yield AgentChangeNoticeOptions(p6, p6B, p9_p9B, sl1_sl2)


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
            "p6" -> invalidValue,
            "p6_B" -> AgentChangeNoticeOptions.noChange.toString,
            "p9_p9B" -> AgentChangeNoticeOptions.noChange.toString,
            "sl1_sl2" -> AgentChangeNoticeOptions.noChange.toString
          )

          json.validate[AgentChangeNoticeOptions].isError mustBe true
      }
    }
    "must serialise" in {
      forAll(genAgentChangeNoticeOptions) {
        agentChangeNoticeOptions =>
        Json.toJson(agentChangeNoticeOptions) mustEqual Json.obj(
          "p6" -> JsString(agentChangeNoticeOptions.p6.toString),
          "p6B" -> JsString(agentChangeNoticeOptions.p6B.toString),
          "p9_p9B" -> JsString(agentChangeNoticeOptions.p9_p9B.toString),
          "sl1_sl2" -> JsString(agentChangeNoticeOptions.sl1_sl2.toString)
        )
    }
  }
}
}
