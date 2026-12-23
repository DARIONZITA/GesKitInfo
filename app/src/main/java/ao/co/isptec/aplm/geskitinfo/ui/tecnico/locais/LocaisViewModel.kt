package ao.co.isptec.aplm.geskitinfo.ui.tecnico.locais

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ao.co.isptec.aplm.geskitinfo.data.model.Local
import ao.co.isptec.aplm.geskitinfo.data.model.Localizacao
import ao.co.isptec.aplm.geskitinfo.data.repository.RepositorioDemo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class LocaisViewModel : ViewModel() {

    private val consultaPesquisa = MutableStateFlow("")

    val uiState: StateFlow<LocaisUiState> = combine(
        RepositorioDemo.locais,
        consultaPesquisa,
    ) { locais, pesquisa ->
        val termo = pesquisa.trim().lowercase()
        val visiveis = if (termo.isEmpty()) {
            locais
        } else {
            locais.filter { correspondePesquisa(it, termo) }
        }
        LocaisUiState(
            consultaPesquisa = pesquisa,
            locaisVisiveis = visiveis,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LocaisUiState(),
    )

    fun onPesquisaChange(valor: String) {
        consultaPesquisa.value = valor
    }

    private fun correspondePesquisa(local: Local, termo: String): Boolean {
        if (local.nome.lowercase().contains(termo)) return true
        if (local.ehDti && "dti".contains(termo)) return true
        return when (val loc = local.localizacao) {
            is Localizacao.Gps -> "gps".contains(termo) || "${loc.raioMetros}".contains(termo)
            is Localizacao.Wifi -> {
                "wifi".contains(termo) ||
                    "beacon".contains(termo) ||
                    loc.ids.any { it.lowercase().contains(termo) }
            }
        }
    }
}
