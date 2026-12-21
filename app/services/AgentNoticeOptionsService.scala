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
import models.UserAnswers
import models.requests.SetNoticeOptionsRequest
import models.AgentChangeNoticeOptions
import pages.{AgentChangeNoticeOptionsPage, AgentNoticeOptionsPage}
import repositories.SessionRepository
import uk.gov.hmrc.http.HeaderCarrier

import java.time.Instant
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class AgentNoticeOptionsService @Inject()(
                                           payeExbConnector: PayeExbConnector,
                                           sessionRepository: SessionRepository
                                         )(implicit ec: ExecutionContext) {

  def submitNoticeOptions(
                           userAnswers: UserAnswers,
                           credentialId: String,
                           agentReference: String
                         )(implicit hc: HeaderCarrier): Future[Unit] =
    userAnswers.get(AgentChangeNoticeOptionsPage) match {
      case None =>
        Future.failed(new IllegalStateException("AgentChangeNoticeOptionsPage has not been answered"))

      case Some(answers) =>
        val codes = List("P6" -> answers.p6, "P6B" -> answers.p6B, "P9|P9B" -> answers.p9_p9B, "SL12" -> answers.sl1_sl2)

        val setCodes = codes.collect {
          case (code, AgentChangeNoticeOptions.online) => code
        }

        val unsetCodes = codes.collect {
          case (code, AgentChangeNoticeOptions.byPost) => code
        }

        val request = SetNoticeOptionsRequest(
          credentialId = credentialId,
          irAgentId = agentReference,
          setSubServices = setCodes.mkString("|"),
          unsetSubServices = unsetCodes.mkString("|"),
          timestamp = Instant.now().toString,
          serviceName = "PAYE"
        )

        for {
          _ <- payeExbConnector.setNoticeOptions(request)
          updatedAnswers <- Future.fromTry(userAnswers.remove(AgentNoticeOptionsPage).flatMap(_.remove(AgentChangeNoticeOptionsPage)))
          _ <- sessionRepository.set(updatedAnswers)
        } yield ()
    }
}
