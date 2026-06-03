package ua.edu.its.security.ui

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ua.edu.its.security.model.*

class SharedViewModel : ViewModel() {

    val result = MutableLiveData(AssessmentResult())

    fun updateCIA(cia: CIAAssessment) {
        result.value = result.value!!.copy(cia = cia)
    }

    fun updateSecurityIndex(idx: SecurityIndexAssessment) {
        result.value = result.value!!.copy(securityIndex = idx)
    }

    fun addVulnerability(vuln: Vulnerability) {
        val list = result.value!!.vulnerabilities.toMutableList()
        list.add(vuln)
        result.value = result.value!!.copy(vulnerabilities = list)
    }

    fun removeVulnerability(vuln: Vulnerability) {
        val list = result.value!!.vulnerabilities.toMutableList()
        list.remove(vuln)
        result.value = result.value!!.copy(vulnerabilities = list)
    }

    fun updateMeta(name: String, author: String, cls: SecurityClass) {
        result.value = result.value!!.copy(systemName = name, authorName = author, securityClass = cls)
    }

    fun getResult() = result.value!!
}