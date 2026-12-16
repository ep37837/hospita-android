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
    "K013" to R.drawable.doc_k013,
    "K014" to R.drawable.doc_k014,
    "K015" to R.drawable.doc_k015,
    "K016" to R.drawable.doc_k016,
    "K017" to R.drawable.doc_k017,
    "K018" to R.drawable.doc_k018,
    "K019" to R.drawable.doc_k019,
    "K020" to R.drawable.doc_k020,
    "K021" to R.drawable.doc_k021,
    "K022" to R.drawable.doc_k022,
    "K023" to R.drawable.doc_k023,
    "K024" to R.drawable.doc_k024,
    "K025" to R.drawable.doc_k025,
    "K026" to R.drawable.doc_k026,
    "K027" to R.drawable.doc_k027,
    "K028" to R.drawable.doc_k028,
    "K029" to R.drawable.doc_k029,
    "K030" to R.drawable.doc_k030,
    "K031" to R.drawable.doc_k031,
    "K032" to R.drawable.doc_k032,
    "K033" to R.drawable.doc_k033,
    "K034" to R.drawable.doc_k034,
    "K035" to R.drawable.doc_k035,
    "K036" to R.drawable.doc_k036,
    "K037" to R.drawable.doc_k037,
    "K038" to R.drawable.doc_k038,
    "K039" to R.drawable.doc_k039,
    "K040" to R.drawable.doc_k040,
)

/** 医生姓名 → 医生编码（对齐 tb_doctor K001~K041）；会话列表只给姓名时用来找本人头像。 */
private val doctorCodesByName: Map<String, String> = mapOf(
    "张三" to "K001", "李四" to "K002", "王五" to "K003", "赵六" to "K004",
    "刘七" to "K005", "陈八" to "K006", "周文清" to "K007", "陈静" to "K008",
    "刘敏" to "K009", "黄晓" to "K010", "徐明" to "K011", "何静" to "K012",
    "王振国" to "K013", "李慧敏" to "K014", "张立新" to "K015", "陈雅琴" to "K016",
    "王海涛" to "K017", "刘思远" to "K018", "赵敏华" to "K019", "孙志强" to "K020",
    "周琳" to "K021", "吴建国" to "K022", "郑晓东" to "K023", "马丽娟" to "K024",
    "杨帆" to "K025", "徐国强" to "K026", "何晓峰" to "K027", "林雪梅" to "K028",
    "高文君" to "K029", "谢婉如" to "K030", "邓志刚" to "K031", "罗佳" to "K032",
    "唐建平" to "K033", "冯丽" to "K034", "韩雪松" to "K035", "曹颖" to "K036",
    "蒋文博" to "K037", "沈婷婷" to "K038", "崔浩然" to "K039", "范雨欣" to "K040",
    "赵雅静" to "K041",
)

/** 按医生姓名查编码；查不到返回 null，DoctorAvatar 会退回姓氏首字头像。 */
fun doctorCodeByName(name: String?): String? = name?.trim()?.let { doctorCodesByName[it] }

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