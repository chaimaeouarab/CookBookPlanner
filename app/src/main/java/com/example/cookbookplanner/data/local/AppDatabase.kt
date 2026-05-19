package com.example.cookbookplanner.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.cookbookplanner.data.model.MealPlan
import com.example.cookbookplanner.data.model.Recipe
import com.example.cookbookplanner.data.model.ShoppingItem

// On déclare les 3 tableaux et la version de la base
//Fait le lien entre le Dao et fichier de donnée.
@Database(
    entities = [Recipe::class, MealPlan::class, ShoppingItem::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Room va créer ces DAO automatiquement
    abstract fun recipeDao(): RecipeDao
    abstract fun mealPlanDao(): MealPlanDao
    abstract fun shoppingDao(): ShoppingDao

    companion object {
        // Instance unique de la base (Singleton)
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Migration de version 1 vers version 2
        private val MIGRATION_1_2 = object : androidx.room.migration.Migration(1, 2) {
            override fun migrate(database: androidx.sqlite.db.SupportSQLiteDatabase) {
                // Ajouter la colonne imageUri à la table recipes
                database.execSQL("ALTER TABLE recipes ADD COLUMN imageUri TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cookbook_database" // nom du fichier de la base
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}