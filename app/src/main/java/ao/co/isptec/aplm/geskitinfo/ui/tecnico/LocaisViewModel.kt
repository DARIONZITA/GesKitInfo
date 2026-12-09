package ao.co.isptec.aplm.geskitinfo.ui.tecnico

import androidx.lifecycle.ViewModel
import ao.co.isptec.aplm.geskitinfo.data.mock.LocalMock
import ao.co.isptec.aplm.geskitinfo.data.mock.MockData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class LocaisStep {
    LISTA,
    REGISTAR,
    DETALHE
}

data class LocaisUiState(
    val step: LocaisStep = LocaisStep.LISTA,
    val locais: List<LocalMock> = MockData.locais,
    val pesquisa: String = "",
    val localSelecionado: LocalMock? = null,
    // Formulário de registo
    val nomeForm: String = "",
    val tipoForm: String = "GPS",
    val latitudeForm: String = "-8.920412",
    val longitudeForm: String = "13.186207",
    val raioForm: String = "50",
    val ssidInputForm: String = "",
    val ssidsForm: List<String> = emptyList(),
    val erroForm: String? = null
)

class LocaisViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LocaisUiState())
    val uiState: StateFlow<LocaisUiState> = _uiState.asStateFlow()

    fun locaisFiltrados(): List<LocalMock> {
        val q = _uiState.value.pesquisa.trim()
        if (q.isEmpty()) return _uiState.value.locais
        return _uiState.value.locais.filter {
            it.nome.contains(q, ignoreCase = true) ||
                it.tipo.contains(q, ignoreCase = true)
        }
    }

    fun onPesquisaChange(query: String) {
        _uiState.value = _uiState.value.copy(pesquisa = query)
    }

    fun onAbrirDetalhe(local: LocalMock) {
        _uiState.value = _uiState.value.copy(
            step = LocaisStep.DETALHE,
            localSelecionado = local
        )
    }

    fun onAbrirRegistar() {
        _uiState.value = _uiState.value.copy(
            step = LocaisStep.REGISTAR,
            nomeForm = "",
            tipoForm = "GPS",
            latitudeForm = "-8.920412",
            longitudeForm = "13.186207",
            raioForm = "50",
            ssidInputForm = "",
            ssidsForm = emptyList(),
            erroForm = null
        )
    }

    fun onVoltarLista() {
        _uiState.value = _uiState.value.copy(
            step = LocaisStep.LISTA,
            localSelecionado = null,
            erroForm = null
        )
    }

    fun onNomeFormChange(nome: String) {
        _uiState.value = _uiState.value.copy(nomeForm = nome, erroForm = null)
    }

    fun onTipoFormChange(tipo: String) {
        _uiState.value = _uiState.value.copy(tipoForm = tipo, erroForm = null)
    }

    fun onLatitudeChange(lat: String) {
        _uiState.value = _uiState.value.copy(latitudeForm = lat, erroForm = null)
    }

    fun onLongitudeChange(lng: String) {
        _uiState.value = _uiState.value.copy(longitudeForm = lng, erroForm = null)
    }

    fun onRaioChange(raio: String) {
        _uiState.value = _uiState.value.copy(raioForm = raio.filter { it.isDigit() }, erroForm = null)
    }

    fun onUsarLocalizacaoAtual() {
        _uiState.value = _uiState.value.copy(
            latitudeForm = "-8.920412",
            longitudeForm = "13.186207",
            erroForm = null
        )
    }

    fun onSsidInputChange(ssid: String) {
        _uiState.value = _uiState.value.copy(ssidInputForm = ssid, erroForm = null)
    }

    fun onAdicionarSsid(ssid: String? = null) {
        val valor = (ssid ?: _uiState.value.ssidInputForm).trim()
        if (valor.isEmpty()) return
        val atuais = _uiState.value.ssidsForm
        val novos = if (atuais.any { it.equals(valor, ignoreCase = true) }) {
            atuais
        } else {
            atuais + valor
        }
        _uiState.value = _uiState.value.copy(
            ssidsForm = novos,
            ssidInputForm = if (ssid == null) "" else _uiState.value.ssidInputForm,
            erroForm = null
        )
    }

    fun onRemoverSsid(ssid: String) {
        _uiState.value = _uiState.value.copy(
            ssidsForm = _uiState.value.ssidsForm.filterNot { it == ssid }
        )
    }

    fun onGuardarLocal(): Boolean {
        val s = _uiState.value
        val nome = s.nomeForm.trim()
        if (nome.isEmpty()) {
            _uiState.value = s.copy(erroForm = "Indique o nome do local.")
            return false
        }

        val novo = if (s.tipoForm == "GPS") {
            val lat = s.latitudeForm.replace(',', '.').toDoubleOrNull()
            val lng = s.longitudeForm.replace(',', '.').toDoubleOrNull()
            val raio = s.raioForm.toIntOrNull()
            if (lat == null || lng == null) {
                _uiState.value = s.copy(erroForm = "Indique latitude e longitude válidas.")
                return false
            }
            if (raio == null || raio !in 10..1000) {
                _uiState.value = s.copy(erroForm = "O raio deve estar entre 10 e 1000 metros.")
                return false
            }
            LocalMock(
                id = "loc-${System.currentTimeMillis()}",
                nome = nome,
                tipo = "GPS",
                latitude = lat,
                longitude = lng,
                raioMetros = raio,
                criadoPor = MockData.TECNICO_NOME,
                criadoEm = "09/12/2026, 10:50"
            )
        } else {
            if (s.ssidsForm.isEmpty()) {
                _uiState.value = s.copy(erroForm = "Adicione pelo menos uma rede Wi-Fi.")
                return false
            }
            LocalMock(
                id = "loc-${System.currentTimeMillis()}",
                nome = nome,
                tipo = "WIFI",
                ssids = s.ssidsForm,
                criadoPor = MockData.TECNICO_NOME,
                criadoEm = "09/12/2026, 10:50"
            )
        }

        _uiState.value = s.copy(
            locais = listOf(novo) + s.locais,
            step = LocaisStep.LISTA,
            erroForm = null
        )
        return true
    }

    fun onExcluirLocalSelecionado() {
        val alvo = _uiState.value.localSelecionado ?: return
        _uiState.value = _uiState.value.copy(
            locais = _uiState.value.locais.filterNot { it.id == alvo.id },
            step = LocaisStep.LISTA,
            localSelecionado = null
        )
    }
}
