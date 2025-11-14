package controllers

import model.TodoItem
import model.api.request.{CreateTodoItemRequest, UpdateTodoItemRequest}
import model.api.response.{CreateTodoItemResponse, GetTodoItemResponse, UpdateTodoItemResponse}
import org.scalacheck._
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.must.Matchers.convertToAnyMustWrapper
import org.scalatest.matchers.should.Matchers.convertToAnyShouldWrapper
import org.scalatestplus.scalacheck.ScalaCheckPropertyChecks.forAll
import play.api.Play.materializer
import play.api.inject.bind
import play.api.inject.guice.GuiceApplicationBuilder
import play.api.libs.json.{JsArray, JsValue, Json}
import play.api.mvc.Result
import play.api.test.FakeRequest
import play.api.test.Helpers._
import repository.TodoListRepositoryImpl
import service.{TodoListService, UuidGeneratorService}
import uk.gov.hmrc.mongo.MongoComponent
import uk.gov.hmrc.mongo.test.DefaultPlayMongoRepositorySupport

import java.util.UUID
import scala.collection.mutable.ListBuffer
import scala.concurrent.{ExecutionContextExecutor, Future}

class TodoListControllerItSpec extends AnyFreeSpecLike with DefaultPlayMongoRepositorySupport[TodoItem] {

  private val app = GuiceApplicationBuilder()
    .overrides(
      bind[MongoComponent].toInstance(mongoComponent)
    )
    .build()

  override protected val repository: TodoListRepositoryImpl = app.injector.instanceOf[TodoListRepositoryImpl]

  override protected def checkTtlIndex = false

  private implicit val ec: ExecutionContextExecutor = scala.concurrent.ExecutionContext.global

//  private val items = ListBuffer(
//    TodoItem(
//      UUID.fromString("d77c8455-5773-41e6-9731-3d8465b0495d"),
//      "some task 1",
//      "some description test 1",
//      None,
//      completed = true
//    ),
//    TodoItem(
//      UUID.fromString("2276c10f-6963-43db-84a8-826eec3a83ad"),
//      "some task 2",
//      "some description test 2",
//      None,
//      completed = true
//    ),
//    TodoItem(
//      UUID.fromString("f9568892-e8a0-4a4d-88be-90416aed33f6"),
//      "some task 3",
//      "some description test 3",
//      None,
//      completed = true
//    )
//  )

  implicit private val uuidGeneratorService: UuidGeneratorService = new UuidGeneratorService {
    override def generate: UUID = UUID.fromString("f9568892-e8a0-4a4d-88be-90416aed33f6")
  }

  private val todoListService: TodoListService = new TodoListService(repository)

  private val underTest = new TodoListController(stubControllerComponents(), todoListService, uuidGeneratorService)

  val id1: UUID = UUID.fromString("7db55b80-4315-4e38-9142-38e9f4a4d7cf")
  val id2: UUID = UUID.fromString("5d2847a3-bed0-4190-aa59-bfebe20fdc7c")
  val id3: UUID = UUID.fromString("bb36b10d-d64b-4d0b-9366-6d42261d7de6")
  val todoItem1 = TodoItem(id1, "task", "description", None, false)
  val todoItem2 = TodoItem(id2, "task", "description", None, false)
  val todoItem3 = TodoItem(id3, "task", "description", None, false)

  override protected def beforeEach(): Unit = {
    super.beforeEach()
    deleteAll()
    ListBuffer(todoItem1, todoItem2, todoItem3).foreach(insert)
  }

  "TodoListController" - {
    ".getAll" - {
      "should process a getAll request" in {

        val expected = Json.toJson(ListBuffer(todoItem1, todoItem2, todoItem3)).as[JsArray].value.toSet

        val result: Future[Result] = underTest.getAll()(FakeRequest("GET", "/getAll"))
        status(result) mustBe OK
        (contentAsJson(result) \ "items").as[JsArray].value.toSet.size shouldBe 3
        (contentAsJson(result) \ "items").as[JsArray].value.toSet mustBe expected
      }
    }

    ".getItem" - {
      "should process a getItem request" in {

        val result: Future[Result] = underTest.getItem(id1)(FakeRequest("GET", "/getItem/7db55b80-4315-4e38-9142-38e9f4a4d7cf"))

        status(result) mustBe OK
        contentAsJson(result) mustBe Json.toJson(GetTodoItemResponse(Some(todoItem1)))
      }
    }

    ".createItem" - {
      "should process an createItem request" in {

        val todDoItem = CreateTodoItemRequest("some task 1", "some description", None)

        val id = UUID.fromString("f9568892-e8a0-4a4d-88be-90416aed33f6")

        val request = FakeRequest("POST", "/")
          .withBody(Json.toJson(todDoItem))
          .withHeaders("Content-Type" -> "application/json")

        val result = underTest.createItem()(request)

        status(result) shouldBe OK
        contentAsJson(result) mustBe Json.toJson(CreateTodoItemResponse(id))
      }
    }

    ".updateItem" - {
      "should return a 200 if the request is processed successfully" in {

        val todoItem = UpdateTodoItemRequest("updated task", "updated description", None, false)

        val request = FakeRequest("POST", "/update/7db55b80-4315-4e38-9142-38e9f4a4d7cf")
          .withBody(Json.toJson(todoItem))
          .withHeaders("Content-Type" -> "application/json")

        val result = underTest.updateItem(id1)(request)

        status(result) shouldBe OK
        contentAsJson(result) mustBe Json.toJson(UpdateTodoItemResponse(id1))
      }

      "should return an internal server error if the update request is not processed successfully" in {

//        val request = FakeRequest("POST", "/update/1")
//          .withBody(Json.toJson(""))
//          .withHeaders("Content-Type" -> "application/json")
//
//        val result = underTest.updateItem(UUID.fromString("1"))(request)
//
//        status(result) shouldBe INTERNAL_SERVER_ERROR
//        contentAsJson(result) mustBe Json.toJson("something failed")
      }
    }

    ".deleteAll" - {
      "should return NoContent if the request is processed successfully" in {

        val result: Future[Result] = underTest.deleteAll()(FakeRequest("DELETE", "/deleteALL"))

        status(result) shouldBe NO_CONTENT
      }
    }

    ".deleteItem" - {
      "should return NoContent if the request is processed successfully" in {

        val result: Future[Result] = underTest.deleteItem(id1)(FakeRequest("DELETE", s"/delete/${id1}"))

        status(result) shouldBe NO_CONTENT
      }
    }
  }

  "Generators" - {
    "generator driven property check example" in {

      def magic(number: Int): String = if (number % 2 == 0) "even number" else "odd number"

      val evenInts = for (n <- Gen.choose(-1000, 1000)) yield 2 * n
      val oddInts  = for (n <- Gen.choose(-1000, 1000)) yield (2 * n) + 1

      forAll(evenInts) { n =>
        magic(n) == "even number"
      }

      forAll(oddInts) { n =>
        magic(n) == "odd number"
      }
    }
  }
}
