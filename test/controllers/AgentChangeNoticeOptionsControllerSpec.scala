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

package controllers

import base.SpecBase
import controllers.actions.FakeAgentIdentifierAction
import forms.AgentChangeNoticeOptionsFormProvider
import models.{AgentChangeNoticeOptions, NormalMode, UserAnswers}
import navigation.{FakeNavigator, Navigator}
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar
import pages.AgentChangeNoticeOptionsPage
import play.api.inject.bind
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import repositories.SessionRepository
import views.html.agent.AgentChangeNoticeOptionsView

import scala.concurrent.Future

class AgentChangeNoticeOptionsControllerSpec extends SpecBase with MockitoSugar {

  def onwardRoute = Call("GET", "/foo")

  private val agentReference = FakeAgentIdentifierAction.enrolmentReference.value
  lazy val agentChangeNoticeOptionsRoute = noticeOptions.routes.AgentChangeNoticeOptionsController.onPageLoad(NormalMode).url

  val formProvider = new AgentChangeNoticeOptionsFormProvider()
  val form = formProvider()

  "AgentChangeNoticeOptions Controller" - {

    "must return OK and the correct view for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, agentChangeNoticeOptionsRoute)

        val result = route(application, request).value

        val view = application.injector.instanceOf[AgentChangeNoticeOptionsView]

        status(result) mustEqual OK
        contentAsString(result) mustEqual view(form, NormalMode, agentReference)(request, messages(application)).toString
      }
    }

    "must populate the view correctly on a GET when the question has previously been answered" in {

      val previousAnswers = AgentChangeNoticeOptions(
        AgentChangeNoticeOptions.Option1,
        AgentChangeNoticeOptions.Option2,
        AgentChangeNoticeOptions.Option3,
        AgentChangeNoticeOptions.Option1
      )

      val userAnswers = UserAnswers(userAnswersId).set(AgentChangeNoticeOptionsPage, previousAnswers).success.value

      val application = applicationBuilder(userAnswers = Some(userAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, agentChangeNoticeOptionsRoute)

        val view = application.injector.instanceOf[AgentChangeNoticeOptionsView]

        val result = route(application, request).value

        status(result) mustEqual OK
        contentAsString(result) mustEqual view(form.fill(previousAnswers), NormalMode, agentReference)(request, messages(application)).toString
      }
    }


    "must redirect to the next page when valid data is submitted" in {

      val mockSessionRepository = mock[SessionRepository]

      when(mockSessionRepository.set(any())) thenReturn Future.successful(true)

      val application =
        applicationBuilder(userAnswers = Some(emptyUserAnswers))
          .overrides(
            bind[Navigator].toInstance(new FakeNavigator(onwardRoute)),
            bind[SessionRepository].toInstance(mockSessionRepository)
          )
          .build()

      running(application) {
        val request =
          FakeRequest(POST, agentChangeNoticeOptionsRoute)
            .withFormUrlEncodedBody(
              "value1" -> AgentChangeNoticeOptions.Option1.toString,
              "value2" -> AgentChangeNoticeOptions.Option2.toString,
              "value3" -> AgentChangeNoticeOptions.Option1.toString,
              "value4" -> AgentChangeNoticeOptions.Option1.toString
            )

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual onwardRoute.url
      }
    }


    "must return a Bad Request and errors when invalid data is submitted" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers)).build()

      running(application) {
        val formData = Map(
          "value1" -> "invalid value",
          "value2" -> AgentChangeNoticeOptions.Option1.toString,
          "value3" -> AgentChangeNoticeOptions.Option1.toString,
          "value4" -> AgentChangeNoticeOptions.Option1.toString
        )

        val request =
          FakeRequest(POST, agentChangeNoticeOptionsRoute)
            .withFormUrlEncodedBody(formData.toSeq *)

        val boundForm = form.bind(formData)

        val view = application.injector.instanceOf[AgentChangeNoticeOptionsView]

        val result = route(application, request).value

        status(result) mustEqual BAD_REQUEST
        contentAsString(result) mustEqual view(boundForm, NormalMode, agentReference)(request, messages(application)).toString
      }
    }

    "must redirect to Journey Recovery for a GET if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request = FakeRequest(GET, agentChangeNoticeOptionsRoute)

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.JourneyRecoveryController.onPageLoad().url
      }
    }


    "redirect to Journey Recovery for a POST if no existing data is found" in {

      val application = applicationBuilder(userAnswers = None).build()

      running(application) {
        val request =
          FakeRequest(POST, agentChangeNoticeOptionsRoute)
            .withFormUrlEncodedBody(
              "value1" -> AgentChangeNoticeOptions.Option1.toString,
              "value2" -> AgentChangeNoticeOptions.Option2.toString,
              "value3" -> AgentChangeNoticeOptions.Option1.toString,
              "value4" -> AgentChangeNoticeOptions.Option1.toString
            )

        val result = route(application, request).value

        status(result) mustEqual SEE_OTHER
        redirectLocation(result).value mustEqual routes.JourneyRecoveryController.onPageLoad().url
      }
    }
  }
}
