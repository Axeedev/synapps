package com.example.synapps.presentation.screens.fragments

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.synapps.domain.entities.Book
import com.example.synapps.presentation.other_icons.CustomIcons
import com.example.synapps.utils.toBookTitle
import com.example.synapps.utils.toReadableCardFormat


@Composable
fun CardBook(
    modifier: Modifier = Modifier,
    bookWithCards: Book,
    onBookClicked: () -> Unit
) {

    ElevatedCard(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .clickable{onBookClicked.invoke()},
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(width = 72.dp, height = 104.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (true) {
                            MaterialTheme.colorScheme.errorContainer
                        } else {
                            Color.Transparent
                        }
                    )
            ) {
//                imageUrl?.let {
//                    AsyncImage(
//                        model = imageUrl,
//                        contentDescription = "image"
//                    )
//                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier.padding(horizontal = 24.dp)
        ) {

            bookWithCards.title.toBookTitle().forEachIndexed { index, string ->
                if (index == 0) {
                    Text(
                        text = string,
                        maxLines = 1,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 30.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                } else{
                    Text(
                        text = string,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 30.sp,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Text(
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                text = bookWithCards.authors,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            Button(
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.onPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            onClick = { }
        ) {
            Icon(
                imageVector = CustomIcons.Bookmark,
                contentDescription = "saved cards",
                tint = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "0 сохранённых",
                color = MaterialTheme.colorScheme.secondary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
        }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
fun ButtonWithPosition(
    modifier: Modifier = Modifier,
    position: Position = Position.LEFT,
    onLeftClick: () -> Unit,
    onRightClick: () -> Unit,
    mids: Int,
    tips: Int
) {
    when (position) {
        Position.LEFT -> {
            Button(
                modifier = modifier,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp),
                onClick = { onLeftClick.invoke() }
            ) {
                Text(
                    text = "$mids Майдов",
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }

        }

        Position.RIGHT -> {
            Button(
                modifier = modifier,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp),
                onClick = { onRightClick.invoke() }
            ) {
                Text(
                    text = "$tips заметок",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

fun String.clipText(): List<String> {
    return chunked(14)

}

enum class Position {
    LEFT, RIGHT
}

@Composable
@Preview
fun Show(

) {
}