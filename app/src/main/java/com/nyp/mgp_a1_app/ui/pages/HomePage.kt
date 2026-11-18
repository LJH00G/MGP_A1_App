package com.nyp.mgp_a1_app.ui.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

data class Details(val id: Int, val name: String)

class HomeViewModel : ViewModel()
{
    val nameList = listOf(
        Details(1, "Me"),
        Details(2,"You" )
    )
}

@Composable
fun HomePage(modifier: Modifier = Modifier, viewModel: HomeViewModel = viewModel())
{
    // Main Column
    LazyColumn(modifier)
    {
        items(viewModel.nameList)
        {
            item -> Row(modifier)
            {
                // Currently gives an error
                //Text("yes")
                Box(modifier.background(MaterialTheme.colorScheme.background))
            }
        }
    }
}