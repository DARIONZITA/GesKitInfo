package ao.co.isptec.aplm.geskitinfo.ui.tecnico.locais

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.model.Local
import ao.co.isptec.aplm.geskitinfo.data.model.Localizacao
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistarLocalViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(
        RegistarLocalUiState(
            existeLocalDti = RepositorioDemo.locais.value.any { it.ehDti },
            marcarComoDti = RepositorioDemo.locais.value.none { it.ehDti },
        )
    )
    val uiState: StateFlow<RegistarLocalUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            RepositorioDemo.locais.collect { locais ->
                val existeDti = locais.any { it.ehDti }
                _uiState.update { atual ->
                    atual.copy(
                        existeLocalDti = existeDti,
                        marcarComoDti = if (existeDti) false else atual.marcarComoDti,
                    )
                }
            }
        }
    }

    fun onNomeChange(valor: String) {
        _uiState.update { it.copy(nome = valor, erroNome = null) }
    }

    fun onTipoChange(tipo: TipoLocalizacaoForm) {
        _uiState.update {
            it.copy(
                tipo = tipo,
                erroCoordenadas = null,
                erroRaio = null,
                erroRedes = null,
            )
        }
    }

    fun onLatitudeChange(valor: String) {
        _uiState.update { it.copy(latitude = valor, erroCoordenadas = null) }
    }

    fun onLongitudeChange(valor: String) {
        _uiState.update { it.copy(longitude = valor, erroCoordenadas = null) }
    }

    fun onRaioChange(valor: String) {
        val apenasDigitos = valor.filter { it.isDigit() }
        _uiState.update { it.copy(raioMetros = apenasDigitos, erroRaio = null) }
    }

    fun onSsidChange(valor: String) {
        _uiState.update { it.copy(ssidDigitado = valor, erroRedes = null) }
    }

    fun onMarcarComoDtiChange(marcado: Boolean) {
        _uiState.update { it.copy(marcarComoDti = marcado) }
    }

    fun usarLocalizacaoActual() {
        if (_uiState.value.aObterGps || _uiState.value.aGuardar) return
        viewModelScope.launch {
            _uiState.update { it.copy(aObterGps = true, erroCoordenadas = null) }
            delay(450)
            _uiState.update {
                it.copy(
                    aObterGps = false,
                    latitude = "-8.920412",
                    longitude = "13.186207",
                )
            }
        }
    }

    fun adicionarSsidDigitado() {
        val estado = _uiState.value
        val ssid = estado.ssidDigitado.trim()
        if (ssid.isEmpty()) {
            _uiState.update { it.copy(erroRedes = "Introduza o nome da rede (SSID).") }
            return
        }
        if (estado.redesAdicionadas.any { it.equals(ssid, ignoreCase = true) }) {
            _uiState.update {
                it.copy(
                    ssidDigitado = "",
                    erroRedes = "A rede \"$ssid\" já foi adicionada.",
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                ssidDigitado = "",
                redesAdicionadas = it.redesAdicionadas + ssid,
                erroRedes = null,
            )
        }
    }

    fun alternarRedeSugerida(ssid: String) {
        _uiState.update { estado ->
            val jaExiste = estado.redesAdicionadas.any { it.equals(ssid, ignoreCase = true) }
            val novaLista = if (jaExiste) {
                estado.redesAdicionadas.filterNot { it.equals(ssid, ignoreCase = true) }
            } else {
                estado.redesAdicionadas + ssid
            }
            estado.copy(
                redesAdicionadas = novaLista,
                erroRedes = null,
            )
        }
    }

    fun removerRede(ssid: String) {
        _uiState.update { estado ->
            estado.copy(
                redesAdicionadas = estado.redesAdicionadas.filterNot { it == ssid },
            )
        }
    }

    fun guardarLocal() {
        val estado = _uiState.value
        if (estado.aGuardar) return

        val nomeLimpo = estado.nome.trim()
        var erroNome: String? = null
        var erroCoordenadas: String? = null
        var erroRaio: String? = null
        var erroRedes: String? = null

        if (nomeLimpo.isEmpty()) {
            erroNome = "Informe o nome do local."
        }

        val localizacao: Localizacao? = when (estado.tipo) {
            TipoLocalizacaoForm.GPS -> {
                val lat = estado.latitude.trim().replace(',', '.').toDoubleOrNull()
                val lon = estado.longitude.trim().replace(',', '.').toDoubleOrNull()
                val raio = estado.raioMetros.trim().toIntOrNull()

                if (lat == null || lon == null || lat !in -90.0..90.0 || lon !in -180.0..180.0) {
                    erroCoordenadas = "Informe latitude e longitude válidas."
                }
                if (raio == null || raio !in 10..1000) {
                    erroRaio = "O raio deve estar entre 10 e 1000 metros."
                }

                if (erroCoordenadas == null && erroRaio == null && lat != null && lon != null && raio != null) {
                    Localizacao.Gps(
                        latitude = lat,
                        longitude = lon,
                        raioMetros = raio,
                    )
                } else {
                    null
                }
            }

            TipoLocalizacaoForm.WIFI -> {
                if (estado.redesAdicionadas.isEmpty()) {
                    erroRedes = "Adicione pelo menos uma rede WiFi ou Beacon."
                    null
                } else {
                    Localizacao.Wifi(ids = estado.redesAdicionadas)
                }
            }
        }

        if (erroNome != null || localizacao == null) {
            _uiState.update {
                it.copy(
                    erroNome = erroNome,
                    erroCoordenadas = erroCoordenadas,
                    erroRaio = erroRaio,
                    erroRedes = erroRedes,
                )
            }
            return
        }

        val agora = System.currentTimeMillis()
        val novoLocal = Local(
            id = "loc-$agora",
            nome = nomeLimpo,
            localizacao = localizacao,
            ehDti = !estado.existeLocalDti && estado.marcarComoDti,
            criadoPor = RepositorioDemo.tecnico.nome,
            criadoEm = agora,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(aGuardar = true) }
            delay(750)
            RepositorioDemo.adicionarLocal(novoLocal)
            _uiState.update {
                it.copy(
                    aGuardar = false,
                    guardadoComSucesso = true,
                )
            }
        }
    }
}
