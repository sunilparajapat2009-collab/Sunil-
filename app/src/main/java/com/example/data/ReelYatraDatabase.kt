package com.example.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ReelYatraDao {
    @Query("SELECT * FROM bookings ORDER BY bookingTime DESC")
    fun getAllBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity): Long

    @Query("UPDATE bookings SET status = :status WHERE id = :id")
    suspend fun updateBookingStatus(id: Long, status: String)

    @Query("UPDATE bookings SET rating = :rating, review = :review, status = 'COMPLETED' WHERE id = :id")
    suspend fun submitReview(id: Long, rating: Float, review: String)

    @Query("UPDATE bookings SET paymentStatus = 'PAID', paymentMethod = :method WHERE id = :id")
    suspend fun completePayment(id: Long, method: String)

    @Query("SELECT * FROM creators")
    fun getAllCreators(): Flow<List<CreatorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreator(creator: CreatorEntity)

    @Query("UPDATE creators SET isOnline = :isOnline WHERE id = :id")
    suspend fun updateCreatorOnlineStatus(id: Long, isOnline: Boolean)

    @Query("UPDATE creators SET earnings = earnings + :amount WHERE id = :id")
    suspend fun addCreatorEarnings(id: Long, amount: Double)
}

@Database(entities = [BookingEntity::class, CreatorEntity::class], version = 1, exportSchema = false)
abstract class ReelYatraDatabase : RoomDatabase() {
    abstract fun dao(): ReelYatraDao

    companion object {
        @Volatile
        private var INSTANCE: ReelYatraDatabase? = null

        fun getDatabase(context: Context): ReelYatraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ReelYatraDatabase::class.java,
                    "reelyatra_db"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
