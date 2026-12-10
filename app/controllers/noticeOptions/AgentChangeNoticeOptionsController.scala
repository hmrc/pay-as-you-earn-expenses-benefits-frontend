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

package controllers.noticeOptions

import controllers.actions.*
import forms.AgentChangeNoticeOptionsFormProvider
import models.{AgentChangeNoticeOptions, Mode}
import navigation.Navigator
import pages.{AgentChangeNoticeOptionsPage, AgentNoticeOptionsPage}
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import repositories.SessionRepository
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.agent.AgentChangeNoticeOptionsView

import javax.inject.Inject
import scala.concurrent.{ExecutionContext, Future}

class AgentChangeNoticeOptionsController @Inject()(
                                       override val messagesApi: MessagesApi,
                                       sessionRepository: SessionRepository,
                                       navigator: Navigator,
                                       identify: IdentifierAction,
                                       getData: DataRetrievalAction,
                                       requireData: DataRequiredAction,
                                       formProvider: AgentChangeNoticeOptionsFormProvider,
                                       val controllerComponents: MessagesControllerComponents,
                                       view: AgentChangeNoticeOptionsView
                                     )(implicit ec: ExecutionContext) extends FrontendBaseController with I18nSupport {

  val form = formProvider()

  def onPageLoad(mode: Mode): Action[AnyContent] = (identify andThen getData andThen requireData) {
    implicit request =>

        request.userAnswers.get(AgentNoticeOptionsPage) match {
          case None =>

            Redirect(controllers.noticeOptions.routes.AgentNoticeOptionsController.onPageLoad(mode))

          case Some(_) =>

            val preparedForm = request.userAnswers.get(AgentChangeNoticeOptionsPage) match {

              case None =>
                form.fill(AgentChangeNoticeOptions.defaultAnswers)

              case Some(value) =>
                form.fill(value)
            }

            Ok(view(preparedForm, mode, request.enrolmentReference.value))
        }
    }

  def onSubmit(mode: Mode): Action[AnyContent] = (identify andThen getData andThen requireData).async {
    implicit request =>

      form.bindFromRequest().fold(
        formWithErrors =>
          Future.successful(BadRequest(view(formWithErrors, mode, request.enrolmentReference.value))),

        value =>
          for {
            updatedAnswers <- Future.fromTry(request.userAnswers.set(AgentChangeNoticeOptionsPage, value))
            _              <- sessionRepository.set(updatedAnswers)
          } yield Redirect(navigator.nextPage(AgentChangeNoticeOptionsPage, mode, updatedAnswers))
      )
  }
}
