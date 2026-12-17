package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.ApplianceCategory
import com.example.data.model.ChecklistItemEntity
import com.example.data.model.JobPartUsageEntity
import com.example.data.model.JobStatus
import com.example.data.model.PartItemEntity
import com.example.data.model.PaymentMethod
import com.example.data.model.PaymentStatus
import com.example.data.model.ServiceJobEntity
import com.example.data.model.SyncEventEntity

class AamTypeConverters {
    @TypeConverter
    fun fromCategory(value: ApplianceCategory): String = value.name

    @TypeConverter
    fun toCategory(value: String): ApplianceCategory = ApplianceCategory.valueOf(value)

    @TypeConverter
    fun fromJobStatus(value: JobStatus): String = value.name

    @TypeConverter
    fun toJobStatus(value: String): JobStatus = JobStatus.valueOf(value)

    @TypeConverter
    fun fromPaymentStatus(value: PaymentStatus): String = value.name

    @TypeConverter
    fun toPaymentStatus(value: String): PaymentStatus = PaymentStatus.valueOf(value)

    @TypeConverter
    fun fromPaymentMethod(value: PaymentMethod?): String? = value?.name

    @TypeConverter
    fun toPaymentMethod(value: String?): PaymentMethod? = value?.let { PaymentMethod.valueOf(it) }
}

@Database(
    entities = [
        ServiceJobEntity::class,
        ChecklistItemEntity::class,
        PartItemEntity::class,
        JobPartUsageEntity::class,
        SyncEventEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(AamTypeConverters::class)
abstract class AamDatabase : RoomDatabase() {
    abstract fun serviceDao(): ServiceDao

    companion object {
        @Volatile
        private var INSTANCE: AamDatabase? = null

        fun getInstance(context: Context): AamDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AamDatabase::class.java,
                    "aam_homecare_db"
                ).fallbackToDestructiveMigration(true)
                    .build().also { INSTANCE = it }
            }
        }
    }
}
