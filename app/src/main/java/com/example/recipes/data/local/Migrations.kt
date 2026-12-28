package com.example.recipes.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Version 2 renamed columns in `recipes`, added new ones, and replaced the single
 * `recipe_text` with the `ingredients` and `recipe_steps` tables. The old text becomes step 1.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `recipes_new` (`rid` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT NOT NULL, `description` TEXT, `imgPath` TEXT, `cookingTime` INTEGER NOT NULL, `servings` INTEGER NOT NULL, `difficulty` TEXT NOT NULL, `category` TEXT NOT NULL, `source` TEXT, `notes` TEXT, `isDraft` INTEGER NOT NULL, `isFavorite` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `lastViewedAt` INTEGER)")
        // Adding rid keeps the original order, because lists are sorted by createdAt
        db.execSQL("INSERT INTO `recipes_new` (`rid`, `title`, `description`, `imgPath`, `cookingTime`, `servings`, `difficulty`, `category`, `isDraft`, `isFavorite`, `createdAt`) SELECT `rid`, `title`, `description`, `img_path`, `cooking_time`, 1, 'Легко', 'Ужин', 0, 0, CAST(strftime('%s', 'now') AS INTEGER) * 1000 + `rid` FROM `recipes`")

        db.execSQL("CREATE TABLE IF NOT EXISTS `recipe_steps` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `recipeId` INTEGER NOT NULL, `stepNumber` INTEGER NOT NULL, `instruction` TEXT NOT NULL, FOREIGN KEY(`recipeId`) REFERENCES `recipes`(`rid`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("INSERT INTO `recipe_steps` (`recipeId`, `stepNumber`, `instruction`) SELECT `rid`, 1, `recipe_text` FROM `recipes` WHERE TRIM(`recipe_text`) != ''")

        db.execSQL("DROP TABLE `recipes`")
        db.execSQL("ALTER TABLE `recipes_new` RENAME TO `recipes`")

        db.execSQL("CREATE TABLE IF NOT EXISTS `ingredients` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `recipeId` INTEGER NOT NULL, `text` TEXT NOT NULL, `orderIndex` INTEGER NOT NULL, `isChecked` INTEGER NOT NULL, FOREIGN KEY(`recipeId`) REFERENCES `recipes`(`rid`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_ingredients_recipeId` ON `ingredients` (`recipeId`)")
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_recipe_steps_recipeId` ON `recipe_steps` (`recipeId`)")
    }
}

/** The version was bumped without any schema changes. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) = Unit
}

/** Added the shopping list. */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `shopping_items` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `text` TEXT NOT NULL, `isChecked` INTEGER NOT NULL)")
    }
}

/** Removed the shopping list. */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS `shopping_items`")
    }
}

/** Added what synchronization needs: ids shared between devices, edit times and deleted recipes. */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `recipes` ADD COLUMN `syncId` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `recipes` ADD COLUMN `updatedAt` INTEGER NOT NULL DEFAULT 0")
        db.execSQL("UPDATE `recipes` SET `syncId` = LOWER(HEX(RANDOMBLOB(16))), `updatedAt` = `createdAt`")
        db.execSQL("CREATE TABLE IF NOT EXISTS `deleted_recipes` (`syncId` TEXT NOT NULL, `deletedAt` INTEGER NOT NULL, PRIMARY KEY(`syncId`))")
    }
}
