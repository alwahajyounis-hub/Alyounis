package com.restoration.app.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ==================== 1. ENTITIES (الجداول) ====================

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val userId: Long = 0,
    val fullName: String,
    val phone: String,
    val email: String? = null,
    val city: String = "حماة",
    val isDarkMode: Boolean = false
)

@Entity(
    tableName = "projects",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"]), Index(value = ["serviceType"])]
)
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val projectId: Long = 0,
    val userId: Long,
    val title: String,
    val serviceType: String,     // "إكساء" أو "ترميم منازل"
    val finishingTier: String,   // "اقتصادي" أو "وسط" أو "ديلوكس"
    val areaSqm: Double,
    val status: String = "قيد التنفيذ",
    val estimatedBudget: Double = 0.0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "project_items",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId"])]
)
data class ProjectItemEntity(
    @PrimaryKey(autoGenerate = true) val itemId: Long = 0,
    val projectId: Long,
    val section: String,
    val title: String,
    val quantity: Double = 1.0,
    val unitPrice: Double = 0.0,
    val isCompleted: Boolean = false,
    val hiddenWorkVerified: Boolean = false
) {
    val totalCost: Double get() = quantity * unitPrice
}

@Entity(
    tableName = "project_payments",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["projectId"])]
)
data class ProjectPaymentEntity(
    @PrimaryKey(autoGenerate = true) val paymentId: Long = 0,
    val projectId: Long,
    val stageTitle: String,
    val amountUsd: Double,
    val paymentDate: Long = System.currentTimeMillis(),
    val isPaid: Boolean = false,
    val notes: String? = null
)

data class ProjectWithItems(
    @Embedded val project: ProjectEntity,
    @Relation(
        parentColumn = "projectId",
        entityColumn = "projectId"
    )
    val items: List<ProjectItemEntity>
)

// ==================== 2. DAO (عمليات CRUD) ====================

@Dao
interface RestorationDao {

    // استخدام IGNORE لتجنب حذف المشاريع المرتبطة بـ CASCADE عند الإضافة
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: UserEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProject(project: ProjectEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertProjectItem(item: ProjectItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertPayment(payment: ProjectPaymentEntity): Long

    @Query("SELECT COUNT(*) FROM projects")
    suspend fun getProjectsCount(): Int

    @Query("SELECT * FROM projects WHERE userId = :userId ORDER BY updatedAt DESC")
    fun observeAllProjects(userId: Long): Flow<List<ProjectEntity>>

    @Query("""
        SELECT * FROM projects 
        WHERE userId = :userId 
          AND (:serviceType = 'الكل' OR serviceType = :serviceType)
          AND (title LIKE '%' || :query || '%' OR finishingTier LIKE '%' || :query || '%')
        ORDER BY updatedAt DESC
    """)
    fun searchAndFilterProjects(
        userId: Long,
        serviceType: String,
        query: String
    ): Flow<List<ProjectEntity>>

    @Transaction
    @Query("SELECT * FROM projects WHERE projectId = :projectId")
    fun observeProjectWithItems(projectId: Long): Flow<ProjectWithItems?>

    @Query("SELECT * FROM users WHERE userId = :userId LIMIT 1")
    fun observeUserProfile(userId: Long): Flow<UserEntity?>

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Update
    suspend fun updateProjectItem(item: ProjectItemEntity)

    @Query("UPDATE project_items SET isCompleted = :completed WHERE itemId = :itemId")
    suspend fun toggleItemCompletion(itemId: Long, completed: Boolean)

    @Query("UPDATE users SET isDarkMode = :enabled WHERE userId = :userId")
    suspend fun updateDarkModePreference(userId: Long, enabled: Boolean)

    @Query("UPDATE users SET fullName = :fullName, phone = :phone, city = :city WHERE userId = :userId")
    suspend fun updateUserProfile(userId: Long, fullName: String, phone: String, city: String)

    @Delete
    suspend fun deleteProject(project: ProjectEntity)

    @Delete
    suspend fun deleteProjectItem(item: ProjectItemEntity)

    @Query("DELETE FROM project_items WHERE projectId = :projectId AND isCompleted = 1")
    suspend fun deleteCompletedItems(projectId: Long)
}

@Database(
    entities = [
        UserEntity::class,
        ProjectEntity::class,
        ProjectItemEntity::class,
        ProjectPaymentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RestorationDatabase : RoomDatabase() {
    abstract fun restorationDao(): RestorationDao

    companion object {
        @Volatile
        private var INSTANCE: RestorationDatabase? = null

        fun getDatabase(context: Context): RestorationDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RestorationDatabase::class.java,
                    "restoration_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
