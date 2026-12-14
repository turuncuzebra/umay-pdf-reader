package com.umay.pdfreader.data.repository

import com.umay.pdfreader.core.*
import com.umay.pdfreader.data.*

import com.umay.pdfreader.weather.*
import com.umay.pdfreader.prayer.*
import com.umay.pdfreader.vault.*
import com.umay.pdfreader.shelf.*
import com.umay.pdfreader.ai.*
import com.umay.pdfreader.tts.*
import com.umay.pdfreader.*

import android.content.Context
import com.umay.pdfreader.data.Book
import com.umay.pdfreader.data.BookStore
import com.umay.pdfreader.domain.repository.LibraryRepository
import java.io.File

/**
 * v5.2 — LibraryRepository uygulaması: BookStore okuma-yönetim yüzeyi.
 */
class LibraryRepositoryImpl : LibraryRepository {

    override fun loadBooks(ctx: Context): List<Book> = BookStore.loadBooks(ctx)

    override fun sourceFile(ctx: Context, id: String): File =
        BookStore.sourceFile(ctx, id)

    override fun deleteBook(ctx: Context, id: String) = BookStore.deleteBook(ctx, id)

    override fun ensureCover(ctx: Context, id: String): File? =
        BookStore.ensureCover(ctx, id)
}
