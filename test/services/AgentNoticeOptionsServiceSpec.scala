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

package services

import connectors.PayeExbConnector
import models.{AgentChangeNoticeOptions, AgentNoticeOptions, UserAnswers}
import models.AgentChangeNoticeOptions.{byPost, noChange, online}
import models.requests.SetNoticeOptionsRequest
import org.mockito.ArgumentCaptor
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.*
import org.scalatest.BeforeAndAfterEach
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.freespec.AnyFreeSpec
import org.scalatest.matchers.must.Matchers
import org.scalatestplus.mockito.MockitoSugar
import pages.{AgentChangeNoticeOptionsPage, AgentNoticeOptionsPage}
import repositories.SessionRepository
import uk.gov.hmrc.http.{HeaderCarrier, HttpResponse}
import org.scalatest.TryValues.convertTryToSuccessOrFailure

import java.time.Instant
import scala.concurrent.ExecutionContext.Implicits.global
import scala.concurrent.Future

class AgentNoticeOptionsServiceSpec extends AnyFreeSpec
    with Matchers
    with ScalaFutures
    with MockitoSugar
    with BeforeAndAfterEach {

  implicit val hc: HeaderCarrier = HeaderCarrier()

  private val credentialId = "cred-id-1234"
  private val agentRef = "AB1234"

  private val mockPayeExb = mock[PayeExbConnector]
  private val mockRepository = mock[SessionRepository]

  private val service = new AgentNoticeOptionsService(mockPayeExb, mockRepository)

  private val emptyAnswers =
    UserAnswers("id", lastUpdated = Instant.parse("2026-11-25T12:00:00Z"))

  override def beforeEach(): Unit = {
    reset(mockPayeExb, mockRepository)
    when(mockPayeExb.setNoticeOptions(any[SetNoticeOptionsRequest])(any[HeaderCarrier]))
      .thenReturn(Future.successful(HttpResponse(200)))
    when(mockRepository.set(any[UserAnswers]))
      .thenReturn(Future.successful(true))
  }

  private def answers(changeOptions: AgentChangeNoticeOptions): UserAnswers =
    emptyAnswers
      .set(AgentNoticeOptionsPage, Set(AgentNoticeOptions.Option1)).success.value
      .set(AgentChangeNoticeOptionsPage, changeOptions).success.value

  private def submittedRequest: SetNoticeOptionsRequest = {
    val captor = ArgumentCaptor.forClass(classOf[SetNoticeOptionsRequest])
    verify(mockPayeExb).setNoticeOptions(captor.capture())(any[HeaderCarrier])
    captor.getValue
  }

  private def verifyRequest(setCodes: String, unsetCodes: String): Unit = {
    val request = submittedRequest

    request.credentialId mustBe credentialId
    request.irAgentId mustBe agentRef
    request.setSubServices mustBe setCodes
    request.unsetSubServices mustBe unsetCodes
    request.serviceName mustBe "PAYE"
    Instant.parse(request.timestamp) mustBe a[Instant]
  }

  "submitNoticeOptions" - {

    "must set one Online option and leave unset empty" in {
      val userAnswers = answers(AgentChangeNoticeOptions(online, noChange, noChange, noChange))

      service.submitNoticeOptions(userAnswers, credentialId, agentRef).futureValue

      verifyRequest("P6", "")
    }

    "must unset one By post option and leave set empty" in {
      val userAnswers = answers(AgentChangeNoticeOptions(byPost, noChange, noChange, noChange))

      service.submitNoticeOptions(userAnswers, credentialId, agentRef).futureValue

      verifyRequest("", "P6")
    }

    "must set and unset different options when both Online and By post are selected" in {
      val userAnswers = answers(AgentChangeNoticeOptions(online, byPost, noChange, noChange))

      service.submitNoticeOptions(userAnswers, credentialId, agentRef).futureValue

      verifyRequest("P6", "P6B")
    }

    "must map P9 and P9B to both codes" in {
      val userAnswers = answers(AgentChangeNoticeOptions(noChange, noChange, online, noChange))

      service.submitNoticeOptions(userAnswers, credentialId, agentRef).futureValue

      verifyRequest("P9|P9B", "")
    }

    "must map SL1 and SL2 to SL12" in {
      val userAnswers = answers(AgentChangeNoticeOptions(noChange, noChange, noChange, byPost))

      service.submitNoticeOptions(userAnswers, credentialId, agentRef).futureValue

      verifyRequest("", "SL12")
    }

    "must set all notice options when all are Online" in {
      val userAnswers = answers(AgentChangeNoticeOptions(online, online, online, online))

      service.submitNoticeOptions(userAnswers, credentialId, agentRef).futureValue

      verifyRequest("P6|P6B|P9|P9B|SL12", "")
    }

    "must unset all notice options when all are By post" in {
      val userAnswers = answers(
        AgentChangeNoticeOptions(byPost, byPost, byPost, byPost)
      )

      service.submitNoticeOptions(userAnswers, credentialId, agentRef).futureValue

      verifyRequest("", "P6|P6B|P9|P9B|SL12")
    }
  }
}