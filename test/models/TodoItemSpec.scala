package models

import model.api.request.{CreateTodoItemRequest, UpdateTodoItemRequest}
import org.scalamock.scalatest.MockFactory
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers.convertToAnyShouldWrapper
import service.UuidGeneratorService

import java.time.LocalDate
import java.util.UUID
import scala.language.postfixOps

class TodoItemSpec extends AnyFreeSpecLike with MockFactory {

  implicit val uuidGeneratorService = mock[UuidGeneratorService]
  private val createRequest = new CreateTodoItemRequest("task", "description", None)
  private val updateRequest = new UpdateTodoItemRequest("task", "description", None, false)
  private val id = UUID.fromString("12f17a8c-337b-4be9-bc1f-8fb557b179af")
  private val item = new TodoItem(id, "task", "description", None, false)

  //TODO - part 1
  "TodoItem" - {
    ".apply" - {
      "should create a TodoItem from a CreateTodoItemRequest" in {
        (() => uuidGeneratorService.generate).expects().returning(id)
        TodoItem.apply(createRequest) shouldBe item
      }

      "should create a TodoItem from an id and an UpdateTodoItemRequest" in {
        TodoItem.apply(id, updateRequest) shouldBe item
      }
    }
  }
}
