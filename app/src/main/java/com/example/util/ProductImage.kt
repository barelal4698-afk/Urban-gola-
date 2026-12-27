package com.example.util

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import com.example.R

fun resolveDrawableRes(imageRef: String): Int = when (imageRef) {
    "img_hero_banner" -> R.drawable.img_hero_banner
    "img_cat_fashion_jewellery" -> R.drawable.img_cat_fashion_jewellery
    "img_cat_tech_stationery" -> R.drawable.img_cat_tech_stationery
    "img_cat_food_snacks" -> R.drawable.img_cat_food_snacks
    "ug_launcher_art" -> R.drawable.ug_launcher_art
    else -> R.drawable.img_hero_banner
}

@Composable
fun ProductImage(
    imageRef: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val isUri = imageRef.startsWith("content://") ||
        imageRef.startsWith("file://") ||
        imageRef.startsWith("http://") ||
        imageRef.startsWith("https://")
    val fallbackRes = resolveDrawableRes(imageRef)
    val model: Any = if (isUri) Uri.parse(imageRef) else fallbackRes
    val previewPainter = if (LocalInspectionMode.current) painterResource(fallbackRes) else null

    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = painterResource(R.drawable.img_hero_banner),
        contentScale = contentScale,
        modifier = modifier,
    )
}
