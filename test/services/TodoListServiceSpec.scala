package services

import model.TodoItem
import model.result.{CreateTodoItemResult, GetAllTodoItemsResult, GetTodoItemResult}
import org.junit.Ignore
import org.scalamock.scalatest.MockFactory
import org.scalatest.concurrent.ScalaFutures
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.should.Matchers.convertToAnyShouldWrapper
import repository.TodoListRepository

import java.time.LocalDate
import java.util.UUID
import scala.concurrent.{ExecutionContextExecutor, Future}

@Ignore
class TodoListServiceSpec extends AnyFreeSpecLike with MockFactory with ScalaFutures {

  private implicit val ec: ExecutionContextExecutor = scala.concurrent.ExecutionContext.global
  private val mockRepo = mock[TodoListRepository]
  private val id = UUID.fromString("12f17a8c-337b-4be9-bc1f-8fb557b179af")
  private val item = TodoItem(id, "task", "description", Some(LocalDate.now), false)

  val underTest = new TodoListService(mockRepo)

  //TODO - part 2
  "TodoListService" - {
    ".getItem" in {
      (mockRepo.getItem(_: UUID)).expects(id).returning(Future.successful(None))
      underTest.getItem(id).futureValue shouldBe GetTodoItemResult(None)
    }

    ".getAllItems" in {
      (() => mockRepo.getAll).expects().returning(Future.successful(List.empty))
      underTest.getAllItems.futureValue shouldBe GetAllTodoItemsResult(List.empty)
    }

    ".createItem" in {
      (mockRepo.upsert(_: TodoItem)).expects(item).returning(Future.successful(id))
      underTest.createItem(item).futureValue shouldBe CreateTodoItemResult(id)
    }

    ".updateItem" in {
      (mockRepo.upsert(_: TodoItem)).expects(item).returning(Future.successful(id))
      underTest.updateItem(item).futureValue shouldBe ()
    }

    ".deleteAll" in {
      (() => mockRepo.deleteAll).expects().returning(Future.successful(true))
      underTest.deleteAll().futureValue shouldBe true
    }

    ".deleteItem" in {
      (mockRepo.delete(_: UUID)).expects(id).returning(Future.successful(true))
      underTest.deleteItem(id).futureValue shouldBe true
    }

  }
}
