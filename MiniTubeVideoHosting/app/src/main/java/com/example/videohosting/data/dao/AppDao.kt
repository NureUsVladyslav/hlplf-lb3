package com.example.videohosting.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.videohosting.data.entity.ChannelEntity
import com.example.videohosting.data.entity.CommentEntity
import com.example.videohosting.data.entity.LikeEntity
import com.example.videohosting.data.entity.NotificationEntity
import com.example.videohosting.data.entity.SubscriptionEntity
import com.example.videohosting.data.entity.UserEntity
import com.example.videohosting.data.entity.VideoEntity
import com.example.videohosting.data.model.ChannelListItem
import com.example.videohosting.data.model.CommentListItem
import com.example.videohosting.data.model.VideoListItem

@Dao
interface AppDao {
    @Query("SELECT COUNT(*) FROM users")
    suspend fun countUsers(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<ChannelEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVideos(videos: List<VideoEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<CommentEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLikes(likes: List<LikeEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSubscriptions(subscriptions: List<SubscriptionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Query("SELECT * FROM users ORDER BY id")
    suspend fun getUsers(): List<UserEntity>

    @Query("SELECT * FROM users WHERE id != :currentUserId ORDER BY username")
    suspend fun getUsersExcept(currentUserId: Long): List<UserEntity>

    @Query("""
        SELECT
            v.id,
            v.title,
            v.description,
            v.videoUri,
            v.channelId,
            v.authorUserId,
            v.createdAt,
            c.title AS channelTitle,
            u.username AS authorName,
            (SELECT COUNT(*) FROM likes l WHERE l.videoId = v.id) AS likesCount,
            (SELECT COUNT(*) FROM comments cm WHERE cm.videoId = v.id) AS commentsCount
        FROM videos v
        INNER JOIN channels c ON c.id = v.channelId
        INNER JOIN users u ON u.id = v.authorUserId
        ORDER BY v.createdAt DESC
    """)
    suspend fun getVideoListItems(): List<VideoListItem>

    @Query("""
        SELECT
            v.id,
            v.title,
            v.description,
            v.videoUri,
            v.channelId,
            v.authorUserId,
            v.createdAt,
            c.title AS channelTitle,
            u.username AS authorName,
            (SELECT COUNT(*) FROM likes l WHERE l.videoId = v.id) AS likesCount,
            (SELECT COUNT(*) FROM comments cm WHERE cm.videoId = v.id) AS commentsCount
        FROM videos v
        INNER JOIN channels c ON c.id = v.channelId
        INNER JOIN users u ON u.id = v.authorUserId
        WHERE v.id = :videoId
        LIMIT 1
    """)
    suspend fun getVideoDetails(videoId: Long): VideoListItem?

    @Query("SELECT COUNT(*) FROM likes WHERE videoId = :videoId AND userId = :userId")
    suspend fun countLike(videoId: Long, userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLike(like: LikeEntity)

    @Query("DELETE FROM likes WHERE videoId = :videoId AND userId = :userId")
    suspend fun deleteLike(videoId: Long, userId: Long)

    @Insert
    suspend fun insertComment(comment: CommentEntity)

    @Query("DELETE FROM comments WHERE id = :commentId")
    suspend fun deleteComment(commentId: Long)

    @Query("DELETE FROM comments WHERE videoId = :videoId")
    suspend fun deleteCommentsForVideo(videoId: Long)

    @Query("DELETE FROM likes WHERE videoId = :videoId")
    suspend fun deleteLikesForVideo(videoId: Long)

    @Query("DELETE FROM videos WHERE id = :videoId")
    suspend fun deleteVideoById(videoId: Long)

    @Query("""
        SELECT
            cm.id,
            cm.videoId,
            cm.userId,
            u.username,
            cm.text,
            cm.createdAt
        FROM comments cm
        INNER JOIN users u ON u.id = cm.userId
        WHERE cm.videoId = :videoId
        ORDER BY cm.createdAt DESC
    """)
    suspend fun getCommentsForVideo(videoId: Long): List<CommentListItem>

    @Insert
    suspend fun insertVideo(video: VideoEntity): Long

    @Query("SELECT * FROM channels WHERE ownerUserId = :userId OR :includeAll = 1 ORDER BY title")
    suspend fun getChannelsForUpload(userId: Long, includeAll: Int): List<ChannelEntity>

    @Query("""
        SELECT
            c.id,
            c.title,
            c.description,
            c.ownerUserId,
            u.username AS ownerName,
            (SELECT COUNT(*) FROM videos v WHERE v.channelId = c.id) AS videosCount,
            (SELECT COUNT(*) FROM subscriptions s WHERE s.channelId = c.id) AS subscribersCount,
            CASE WHEN EXISTS(
                SELECT 1 FROM subscriptions s2
                WHERE s2.channelId = c.id AND s2.userId = :userId
            ) THEN 1 ELSE 0 END AS isSubscribed
        FROM channels c
        INNER JOIN users u ON u.id = c.ownerUserId
        ORDER BY c.title
    """)
    suspend fun getChannelListItems(userId: Long): List<ChannelListItem>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSubscription(subscription: SubscriptionEntity)

    @Query("DELETE FROM subscriptions WHERE channelId = :channelId AND userId = :userId")
    suspend fun deleteSubscription(channelId: Long, userId: Long)

    @Query("SELECT userId FROM subscriptions WHERE channelId = :channelId AND userId != :excludeUserId")
    suspend fun getSubscriberIdsForChannel(channelId: Long, excludeUserId: Long): List<Long>

    @Insert
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    suspend fun getNotifications(userId: Long): List<NotificationEntity>

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markNotificationRead(notificationId: Long)
}