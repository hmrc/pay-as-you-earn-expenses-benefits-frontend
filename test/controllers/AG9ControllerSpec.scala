package controllers

import base.SpecBase
import play.api.test.FakeRequest
import play.api.test.Helpers._
import views.html.AgentConfirmNoticeOptions

class AG9ControllerSpec extends SpecBase {

  "AG9 Controller" - {

    "must return OK and the correct view for a GET" in {

      val application = applicationBuilder(userAnswers = Some(emptyUserAnswers)).build()

      running(application) {
        val request = FakeRequest(GET, routes.AG9Controller.onPageLoad().url)

        val result = route(application, request).value

        val view = application.injector.instanceOf[AgentConfirmNoticeOptions]

        status(result) mustEqual OK
        contentAsString(result) mustEqual view()(request, messages(application)).toString
      }
    }
  }
}
