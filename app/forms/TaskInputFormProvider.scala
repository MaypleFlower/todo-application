package forms

import javax.inject.Inject

import forms.mappings.Mappings
import play.api.data.Form

class TaskInputFormProvider @Inject() extends Mappings {

  def apply(): Form[String] =
    Form(
      "value" -> text("taskInput.error.required")
        .verifying(maxLength(100, "taskInput.error.length"))
    )
}
