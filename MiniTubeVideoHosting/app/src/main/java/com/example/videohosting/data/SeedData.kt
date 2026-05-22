package com.example.videohosting.data

import android.content.Context
import com.example.videohosting.R
import com.example.videohosting.data.dao.AppDao
import com.example.videohosting.data.entity.ChannelEntity
import com.example.videohosting.data.entity.CommentEntity
import com.example.videohosting.data.entity.LikeEntity
import com.example.videohosting.data.entity.NotificationEntity
import com.example.videohosting.data.entity.SubscriptionEntity
import com.example.videohosting.data.entity.UserEntity
import com.example.videohosting.data.entity.VideoEntity
import com.example.videohosting.model.UserRole

object SeedData {
    suspend fun ensureSeeded(context: Context, dao: AppDao) {
        if (dao.countUsers() > 0) return

        val now = System.currentTimeMillis()
        val demoVideoUri = "android.resource://${context.packageName}/${R.raw.sample_video}"

        dao.insertUsers(
            listOf(
                UserEntity(id = 1, username = "Гість", role = UserRole.VIEWER.name),
                UserEntity(id = 2, username = "Автор Олексій", role = UserRole.AUTHOR.name),
                UserEntity(id = 3, username = "Адміністратор", role = UserRole.ADMIN.name)
            )
        )

        dao.insertChannels(
            listOf(
                ChannelEntity(
                    id = 1,
                    title = "Світ природи",
                    description = "Відео про ліси, гори, річки, озера та красиві природні місця.",
                    ownerUserId = 2
                ),
                ChannelEntity(
                    id = 2,
                    title = "Погода сьогодні",
                    description = "Короткі відео про погодні явища, хмари, дощ, вітер і сезонні зміни.",
                    ownerUserId = 3
                ),
                ChannelEntity(
                    id = 3,
                    title = "Подорожі Україною",
                    description = "Канал з відео про міста, села, краєвиди та цікаві місця України.",
                    ownerUserId = 2
                )
            )
        )

        dao.insertVideos(
            listOf(
                VideoEntity(
                    id = 1,
                    title = "Ранок у сосновому лісі",
                    description = "Спокійне відео про ранковий ліс, сонячне світло між деревами та звуки природи.",
                    videoUri = demoVideoUri,
                    channelId = 1,
                    authorUserId = 2,
                    createdAt = now - 86_400_000
                ),
                VideoEntity(
                    id = 2,
                    title = "Дощ над містом",
                    description = "Короткий відеофрагмент про хмарну погоду, дощові вулиці та атмосферу після зливи.",
                    videoUri = demoVideoUri,
                    channelId = 2,
                    authorUserId = 3,
                    createdAt = now - 43_200_000
                ),
                VideoEntity(
                    id = 3,
                    title = "Захід сонця біля озера",
                    description = "Відео з красивим краєвидом озера, відображенням сонця у воді та вечірньою природою.",
                    videoUri = demoVideoUri,
                    channelId = 1,
                    authorUserId = 2,
                    createdAt = now - 21_600_000
                ),
                VideoEntity(
                    id = 4,
                    title = "Прогулянка старим містом",
                    description = "Невелике відео з прогулянкою вулицями старого міста, архітектурою та затишними місцями.",
                    videoUri = demoVideoUri,
                    channelId = 3,
                    authorUserId = 2,
                    createdAt = now - 10_800_000
                )
            )
        )

        dao.insertComments(
            listOf(
                CommentEntity(
                    id = 1,
                    videoId = 1,
                    userId = 1,
                    text = "Дуже спокійне відео, гарно підходить для відпочинку.",
                    createdAt = now - 7_200_000
                ),
                CommentEntity(
                    id = 2,
                    videoId = 2,
                    userId = 2,
                    text = "Атмосфера дощу передана дуже добре.",
                    createdAt = now - 3_600_000
                ),
                CommentEntity(
                    id = 3,
                    videoId = 3,
                    userId = 1,
                    text = "Гарний краєвид, особливо момент із заходом сонця.",
                    createdAt = now - 1_800_000
                ),
                CommentEntity(
                    id = 4,
                    videoId = 4,
                    userId = 3,
                    text = "Такі відео добре показують можливості навчального відеохостингу.",
                    createdAt = now - 900_000
                )
            )
        )

        dao.insertLikes(
            listOf(
                LikeEntity(id = 1, videoId = 1, userId = 1, createdAt = now - 5_000_000),
                LikeEntity(id = 2, videoId = 1, userId = 3, createdAt = now - 4_000_000),
                LikeEntity(id = 3, videoId = 2, userId = 1, createdAt = now - 2_000_000),
                LikeEntity(id = 4, videoId = 3, userId = 3, createdAt = now - 1_500_000)
            )
        )

        dao.insertSubscriptions(
            listOf(
                SubscriptionEntity(id = 1, channelId = 1, userId = 1, createdAt = now - 10_000_000),
                SubscriptionEntity(id = 2, channelId = 2, userId = 1, createdAt = now - 9_000_000),
                SubscriptionEntity(id = 3, channelId = 3, userId = 3, createdAt = now - 8_000_000)
            )
        )

        dao.insertNotifications(
            listOf(
                NotificationEntity(
                    id = 1,
                    userId = 1,
                    message = "На каналі Світ природи з'явилося нове відео: Захід сонця біля озера",
                    isRead = false,
                    createdAt = now - 1_000_000
                ),
                NotificationEntity(
                    id = 2,
                    userId = 1,
                    message = "На каналі Погода сьогодні з'явилося нове відео: Дощ над містом",
                    isRead = true,
                    createdAt = now - 500_000
                ),
                NotificationEntity(
                    id = 3,
                    userId = 3,
                    message = "На каналі Подорожі Україною з'явилося нове відео: Прогулянка старим містом",
                    isRead = false,
                    createdAt = now - 300_000
                )
            )
        )
    }
}