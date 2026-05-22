package com.example.videohosting.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.videohosting.data.dao.AppDao
import com.example.videohosting.data.entity.ChannelEntity
import com.example.videohosting.data.entity.CommentEntity
import com.example.videohosting.data.entity.LikeEntity
import com.example.videohosting.data.entity.NotificationEntity
import com.example.videohosting.data.entity.SubscriptionEntity
import com.example.videohosting.data.entity.UserEntity
import com.example.videohosting.data.entity.VideoEntity

@Database(
    entities = [
        UserEntity::class,
        ChannelEntity::class,
        VideoEntity::class,
        CommentEntity::class,
        LikeEntity::class,
        SubscriptionEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun appDao(): AppDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mini_tube_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
