package com.example.synapps.domain.usecases

import com.example.synapps.data.repository.TestRepositoryImpl
import com.example.synapps.domain.repository.BooksRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AddToFavouritesUseCaseTest {

    private lateinit var addToFavouritesUseCase: AddToFavouritesUseCase
    private lateinit var repository: BooksRepository
    private val testDispatcher = StandardTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    @Before
    fun setUp() {
        repository = TestRepositoryImpl()
        addToFavouritesUseCase = AddToFavouritesUseCase(repository)

    }

    @Test
     fun `when add 100 elements then size of collection is 100`(){
         testScope.runTest {
             repeat(10){
                 addToFavouritesUseCase("$it")
             }
             assert(100 == repository.getFavouriteCards().first().size)
         }
    }

    @Test
    fun `when add 10 elements and delete 1 then size is 9`(){
        testScope.launch {
            repeat(10){

            }
        }
    }

}