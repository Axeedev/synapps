package com.example.impl.mappers

import com.example.domain.entities.Book
import com.example.domain.entities.Card
import com.example.domain.entities.Compilation
import com.example.domain.entities.Reference
import com.example.impl.local.dbmodels.BookEntity
import com.example.impl.local.dbmodels.BookWithFavCount
import com.example.impl.local.dbmodels.CardEntity
import com.example.impl.local.dbmodels.CardWithBookEntity
import com.example.impl.local.dbmodels.CompilationEntity
import com.example.impl.local.dbmodels.CompilationWithSize
import com.example.impl.remote.dtos.CardDto

//fun AuthorDto.toAuthor() = Author(
//    id = id,
//    firstName = firstName,
//    lastName = lastName
//)
//fun GenreDto.toGenre() = Genre(
//    id = id,
//    name = name,
//    description = description
//)
//
//
//fun ReferenceDto.toReference() = Reference(
//    pages = pages,
//    originalTexts = originalTexts,
//)
//
//fun TagDto.toTag() = Tag(
//    id = id,
//    type = type,
//    name = name,
//    description = description
//)




fun BookWithFavCount.toBook() = Book(
    id = bookId,
    title = title,
    editionNumber = editionNumber,
    year = year,
    publisher = publisher,
    authors = authors,
    genres = genres,
    coverUrl = coverUrl,
    favCount = favouriteCount
)

fun BookEntity.toBook() = Book(
    id = bookId,
    title = title,
    editionNumber = editionNumber,
    year = year,
    publisher = publisher,
    authors = authors,
    genres = genres,
    coverUrl = coverUrl
)
fun CardWithBookEntity.toCard() = Card(
    id = card.id,
    content = card.content,
    references = Reference(listOf(), listOf()),
    isFavourite = card.isFavourite,
    bookTitle = title,
    author = authors,
)
fun CardDto.toEntity(bookId: String) = CardEntity(
    id = id,
    bookId = bookId,
    content = content ?: "null content"
)

fun Compilation.toCompilationEntity() = CompilationEntity(0, name)

fun CompilationEntity.toCompilation() = Compilation(id, name,0)

fun CardEntity.toCard() = Card(
    id = id,
    content = content,
    bookTitle = "",
    author = "",
    references = Reference(listOf(), listOf()) ,
    isFavourite = isFavourite
)
fun CompilationEntity.toCompilationWithSize(size: Int) = CompilationWithSize(
    id,
    name,
    size
)

fun CompilationWithSize.toCompilation() = Compilation(id,name,size)