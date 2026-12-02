package com.example.data.model

data class TableColumn(
  val id: String,
  val title: String,
  val isVisible: Boolean = true,
  val widthDp: Int = 120
)

object DefaultColumns {
  val defaultList = listOf(
    TableColumn(id = "name", title = "نام دستگاه", isVisible = true, widthDp = 150),
    TableColumn(id = "model", title = "مدل", isVisible = true, widthDp = 130),
    TableColumn(id = "category", title = "دسته‌بندی", isVisible = true, widthDp = 120),
    TableColumn(id = "price", title = "قیمت (تومان)", isVisible = true, widthDp = 120),
    TableColumn(id = "payment", title = "شرایط پرداخت", isVisible = true, widthDp = 130),
    TableColumn(id = "warranty", title = "گارانتی", isVisible = true, widthDp = 90),
    TableColumn(id = "status", title = "وضعیت", isVisible = true, widthDp = 110),
    TableColumn(id = "specs", title = "مشخصات فنی", isVisible = true, widthDp = 180),
    TableColumn(id = "actions", title = "عملیات", isVisible = true, widthDp = 110)
  )
}
