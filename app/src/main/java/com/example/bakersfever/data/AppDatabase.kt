package com.example.bakersfever.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.bakersfever.data.cart.Cart
import com.example.bakersfever.data.cart.CartDao
import com.example.bakersfever.data.order.OrderDao
import com.example.bakersfever.data.order.OrderDetails
import com.example.bakersfever.data.order.OrderIdentification
import com.example.bakersfever.data.order.OrderItem
import com.example.bakersfever.data.product.Product
import com.example.bakersfever.data.product.ProductDao
import com.example.bakersfever.data.user.UserAccount
import com.example.bakersfever.data.user.UserDao
import java.io.File

@Database(
    entities = [Product::class, OrderDetails::class, UserAccount::class, OrderItem::class, Cart::class, OrderIdentification::class],
    version = 13,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun orderDao(): OrderDao
    abstract fun userDao(): UserDao
    abstract fun cartDao(): CartDao

    companion object {
        @Volatile
        private var Instance: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // if the Instance is not null, return it, otherwise create a new database instance.
            return Instance ?: synchronized(this) {
                Room.databaseBuilder(context, AppDatabase::class.java, "app_database")
                    /**
                     * Setting this option in your app's database builder means that Room
                     * permanently deletes all data from the tables in your database when it
                     * attempts to perform a migration with no defined migration path.
                     */
                    .fallbackToDestructiveMigration()
                    .createFromAsset("app_database")
                    .build()
                    .also { Instance = it }
            }
        }
    }
}