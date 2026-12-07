package com.rongchengyishu.his.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rongchengyishu.his.R
import com.rongchengyishu.his.ui.theme.Mint
import com.rongchengyishu.his.ui.theme.Pine

/** 医生头像：有真实照片用照片，没有则退回姓氏首字圆形头像。 */
private val doctorPhotos: Map<String, Int> = mapOf(
    "K001" to R.drawable.doc_k001,
    "K002" to R.drawable.doc_k002,
    "K003" to R.drawable.doc_k003,
    "K004" to R.drawable.doc_k004,
    "K005" to R.drawable.doc_k005,
    "K006" to R.drawable.doc_k006,
    "K007" to R.drawable.doc_k007,
    "K008" to R.drawable.doc_k008,
    "K009" to R.drawable.doc_k009,
    "K010" to R.drawable.doc_k010,
    "K011" to R.drawable.doc_k011,
    "K012" to R.drawable.doc_k012,
)

@Composable
fun DoctorAvatar(
    doctorId: String?,
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    fontSize: TextUnit = 18.sp,
    background: Color = Mint,
) {
    val photo = doctorId?.let { doctorPhotos[it] }
    if (photo != null) {
        Image(
            painter = painterResource(photo),
            contentDescription = "$name 医生",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape),
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(background),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                name.take(1),
                color = Pine,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
            )
        }
    }
}