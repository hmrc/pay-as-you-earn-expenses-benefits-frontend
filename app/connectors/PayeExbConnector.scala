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

package connectors

import config.FrontendAppConfig
import models.clientlist.{ClientListStatus, ClientListStatusRequest, GetAllClientsRequest, GetAllClientsResponse}
import play.api.Logging
import play.api.libs.json.Json
import play.api.libs.ws.JsonBodyWritables.writeableOf_JsValue
import uk.gov.hmrc.http.{HeaderCarrier, HttpResponse, StringContextOps, UpstreamErrorResponse}
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.HttpReads.Implicits.*
import models.requests.SetNoticeOptionsRequest

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class PayeExbConnector @Inject()(val http: HttpClientV2,
                                 val config: FrontendAppConfig
                                )(implicit ec: ExecutionContext) extends Logging {

  def getClientListStatus(credentialId: String)(implicit hc: HeaderCarrier): Future[ClientListStatus] =
    http
      .post(url"${config.payeExbUrl}/client-list/status")
      .withBody(Json.toJson(ClientListStatusRequest(credentialId, config.clientListService, config.clientListGracePeriodSeconds)))
      .execute[ClientListStatus]
      .map { status =>
        logger.info(s"[PayeExbConnector][getClientListStatus] Client list status: $status")
        status
      }
      .recoverWith {
        case e: UpstreamErrorResponse =>
          logger.error(s"[PayeExbConnector][getClientListStatus] paye-exb returned an error: ${e.message}", e)
          Future.failed(e)
        case e =>
          logger.error("[PayeExbConnector][getClientListStatus] unexpected error", e)
          Future.failed(e)
      }

  def getAllClients(request: GetAllClientsRequest)(implicit hc: HeaderCarrier): Future[GetAllClientsResponse] =
    http
      .post(url"${config.payeExbUrl}/clients/all")
      .withBody(Json.toJson(request))
      .execute[GetAllClientsResponse]
      .map { response =>
        logger.info(s"[PayeExbConnector][getAllClients] Returned ${response.totalClients} clients")
        response
      }
      .recoverWith {
        case e: UpstreamErrorResponse =>
          logger.error(s"[PayeExbConnector][getAllClients] paye-exb returned an error: ${e.message}", e)
          Future.failed(e)
        case e =>
          logger.error("[PayeExbConnector][getAllClients] unexpected error", e)
          Future.failed(e)
      }

  def setNoticeOptions(request: SetNoticeOptionsRequest)(implicit hc: HeaderCarrier): Future[HttpResponse] =
    http
      .post(url"${config.payeExbUrl}/set-notice-options")
      .withBody(Json.toJson(request))
      .execute[HttpResponse]
      .flatMap { response =>
        if (response.status >= 200 && response.status < 300) {
          Future.successful(response)
        } else {
          Future.failed(
            UpstreamErrorResponse(
              response.body,
              response.status,
              response.status
            )
          )
        }
      }
      .recoverWith {
        case e: UpstreamErrorResponse =>
          logger.error(s"[PayeExbConnector][SetNoticeOptionsRequest] paye-exb returned an error: ${e.message}", e)
          Future.failed(e)

        case e =>
          logger.error("[PayeExbConnector][SetNoticeOptionsRequest] unexpected error", e)
          Future.failed(e)
      }

}
