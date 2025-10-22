package com.example.synapps.data.mappers

import com.example.synapps.data.local.dbmodels.BookEntity
import com.example.synapps.data.local.dbmodels.CardCompilationCrossRef
import com.example.synapps.data.local.dbmodels.CardEntity
import com.example.synapps.data.local.dbmodels.CardWithBookEntity
import com.example.synapps.data.local.dbmodels.CompilationEntity
import com.example.synapps.data.local.dbmodels.CompilationWithSize
import com.example.synapps.data.remote.dtos.AuthorDto
import com.example.synapps.data.remote.dtos.BookDto
import com.example.synapps.data.remote.dtos.CardDto
import com.example.synapps.data.remote.dtos.GenreDto
import com.example.synapps.data.remote.dtos.ReferenceDto
import com.example.synapps.data.remote.dtos.TagDto
import com.example.synapps.domain.entities.Author
import com.example.synapps.domain.entities.Book
import com.example.synapps.domain.entities.Card
import com.example.synapps.domain.entities.Compilation
import com.example.synapps.domain.entities.Genre
import com.example.synapps.domain.entities.Reference
import com.example.synapps.domain.entities.Tag
import com.example.synapps.domain.entities.Type

fun AuthorDto.toAuthor() = Author(
    id = id,
    firstName = firstName,
    lastName = lastName
)
fun GenreDto.toGenre() = Genre(
    id = id,
    name = name,
    description = description
)


fun ReferenceDto.toReference() = Reference(
    pages = pages,
    originalTexts = originalTexts,
)

fun TagDto.toTag() = Tag(
    id = id,
    type = type,
    name = name,
    description = description
)

fun BookDto.toBookEntity() = BookEntity(
    bookId = id,
    title = title,
    editionNumber = editionNumber,
    year = year,
    publisher = publisher,
    authors = authors,
    genres = genres
)

fun BookEntity.toBook() = Book(
    id = bookId,
    title = title,
    editionNumber = editionNumber,
    year = year,
    publisher = publisher,
    authors = authors,
    genres = genres
)
fun CardWithBookEntity.toCard() = Card(
    id = card.id,
    type = Type.valueOf(card.type.uppercase()),
    context = card.content,
    references = Reference(listOf(), listOf()),
    isFavourite = card.isFavourite,
    bookTitle = title,
    author = authors,
)
fun CardDto.toEntity(bookId: String) = CardEntity(
    id = id,
    bookId = bookId,
    type = type,
    content = context
)

fun Compilation.toCompilationEntity() = CompilationEntity(0, name)

fun CompilationEntity.toCompilation() = Compilation(id, name,0)

fun CardEntity.toCard() = Card(
    id = id,
    type = Type.valueOf(type.uppercase()),
    context = content,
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