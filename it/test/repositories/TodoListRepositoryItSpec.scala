package repositories

import model.TodoItem
import org.mongodb.scala.model.Filters
import org.scalatest.concurrent.{IntegrationPatience, ScalaFutures}
import org.scalatest.freespec.AnyFreeSpecLike
import org.scalatest.matchers.must.Matchers.convertToAnyMustWrapper
import org.scalatest.prop.TableDrivenPropertyChecks.forAll
import org.scalatest.prop.Tables.Table
import org.scalatest.{BeforeAndAfterAll, OptionValues}
import play.api.inject.bind
import play.api.inject.guice.GuiceApplicationBuilder
import uk.gov.hmrc.mongo.MongoComponent
import uk.gov.hmrc.mongo.test.DefaultPlayMongoRepositorySupport

import java.time.LocalDate
import java.util.UUID

class TodoListRepositoryItSpec
    extends AnyFreeSpecLike
    with DefaultPlayMongoRepositorySupport[TodoItem]
    with ScalaFutures
    with IntegrationPatience
    with OptionValues
    with BeforeAndAfterAll {

  private val app = GuiceApplicationBuilder()
    .overrides(
      bind[MongoComponent].toInstance(mongoComponent)
    )
    .build()

  override protected val repository: TodoListRepositoryImpl = app.injector.instanceOf[TodoListRepositoryImpl]
  override protected def checkTtlIndex = false

  private val items = List(
    TodoItem(
      UUID.fromString("d77c8455-5773-41e6-9731-3d8465b0495d"),
      "some task 1",
      "some description test 1",
      None,
      completed = false
    ),
    TodoItem(
      UUID.fromString("164acf9a-a70e-4436-a304-0e63257245e6"),
      "some task 2",
      "some description test 2",
      Some(LocalDate.now()),
      completed = true
    ),
    TodoItem(
      UUID.fromString("0d9a54c8-5033-4c0e-ba0e-4589c2e9c07b"),
      "some task 3",
      "some description test 3",
      None,
      completed = true
    )
  )

  override protected def beforeEach(): Unit = {
    super.beforeEach()
    deleteAll()
    items.foreach(insert)
  }

  "TodoListRepository" - {
    ".getItem" - {
      "should successfully return an item by id" in {
        val todoItems = Table("todo-items", items: _*)

        forAll(todoItems) { todoItem =>
          repository.getItem(todoItem.id).futureValue mustBe Some(todoItem)
        }
      }
    }

    ".getAll" - {
      "should successfully return all items in the collection" in {
        val result = repository.getAll.futureValue.toSet

        result.size mustBe 3
        result mustBe items.toSet
      }
    }

    ".upsert" - {
      "should successfully save a new item" in {
        val todoItems = Table("todo-items", items: _*)

        forAll(todoItems) { todoItem =>
          repository.upsert(todoItem).futureValue mustBe todoItem.id
        }
      }

      "should successfully update an existing item" in {
        val updatedItems = List(
          TodoItem(
            UUID.fromString("d77c8455-5773-41e6-9731-3d8465b0495d"),
            "updated task 1",
            "updated description test 1",
            Some(LocalDate.now()),
            completed = false
          ),
          TodoItem(
            UUID.fromString("164acf9a-a70e-4436-a304-0e63257245e6"),
            "updated task 2",
            "updated description test 2",
            Some(LocalDate.now()),
            completed = true
          ),
          TodoItem(
            UUID.fromString("0d9a54c8-5033-4c0e-ba0e-4589c2e9c07b"),
            "updated task 3",
            "updated description test 3",
            Some(LocalDate.now()),
            completed = true
          )
        )
        val todoItems = Table("todo-items", updatedItems: _*)

        forAll(todoItems) { todoItem =>
          repository.upsert(todoItem).futureValue mustBe todoItem.id

        }

        findAll().futureValue.toSet mustBe updatedItems.toSet
      }
    }

    ".delete" - {
      "should successfully delete a given item by ID" in {
        val todoItems = Table("todo-items", items: _*)

        forAll(todoItems) { todoItem =>
          repository.delete(todoItem.id).futureValue mustBe true
          find(Filters.equal("id", todoItem.id.toString)).futureValue mustBe List.empty
        }
      }
    }

    ".deleteAll" - {
      "should successfully delete all items in the collection" in {
        repository.deleteAll.futureValue mustBe true
        findAll().futureValue mustBe List.empty
      }
    }
  }
}
