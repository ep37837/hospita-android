package com.rongchengyishu.his

import com.rongchengyishu.his.data.demo.DemoData
import com.rongchengyishu.his.data.demo.TriageRules
import com.rongchengyishu.his.data.model.User
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class TriageRulesTest {

    @Test
    fun `儿童年龄段优先儿科`() {
        val (code, _) = TriageRules.classify(age = 6, symptom = "咳嗽两天")
        assertEquals("pediatrics", code)
    }

    @Test
    fun `咳嗽发热命中内科`() {
        val (code, _) = TriageRules.classify(age = 30, symptom = "持续发烧三天，伴有咳嗽和乏力")
        assertEquals("internal_medicine", code)
    }

    @Test
    fun `皮疹命中皮肤科`() {
        val (code, _) = TriageRules.classify(age = 28, symptom = "胳膊上起了红疹很痒")
        assertEquals("dermatology", code)
    }

    @Test
    fun `未命中关键词走全科`() {
        val (code, _) = TriageRules.classify(age = 40, symptom = "最近总觉得状态一般")
        assertEquals("general", code)
    }

    @Test
    fun `科室与医生数据自洽`() {
        val codes = DemoData.departments.map { it.code }.toSet()
        assertTrue(DemoData.doctors.isNotEmpty())
        DemoData.doctors.forEach { doctor ->
            assertTrue("医生 ${doctor.id} 的科室 ${doctor.departmentCode} 不存在", codes.contains(doctor.departmentCode))
        }
    }

    @Test
    fun `排班生成稳定且含未来三天`() {
        val slots = DemoData.slotsFor("K001")
        assertEquals(6, slots.size)
        val formatter = DateTimeFormatter.ofPattern("MM-dd")
        assertEquals(LocalDate.now().format(formatter) + "（今天）", slots.first().date)
        assertEquals(slots, DemoData.slotsFor("K001"))
    }

    @Test
    fun `角色标签映射`() {
        assertEquals("医生", User(roleCode = "DOCTOR").roleLabel)
        assertEquals("患者", User(roleCode = "PATIENT").roleLabel)
        assertEquals("药房", User(roleCode = "PHARMACIST").roleLabel)
    }
}