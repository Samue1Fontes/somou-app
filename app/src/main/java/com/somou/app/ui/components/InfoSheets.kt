package com.somou.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.somou.app.ui.theme.SomouThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpSheet(
    onDismiss: () -> Unit
) {
    val colors = SomouThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceElevated,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column {
                Text(
                    text = "Como usar o Somou?",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = "Passo a passo rápido para somar e organizar qualquer lista.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            HelpStep(
                number = "1",
                title = "Digite o valor e toque em Adicionar",
                description = "O teclado funciona como maquininha: digite 1847 para R\$ 18,47. Só o valor é obrigatório."
            )
            HelpStep(
                number = "2",
                title = "Dê nome para agrupar (opcional)",
                description = "Toque em \"+ Nome\" antes de adicionar. Itens com o mesmo nome se juntam automaticamente (\"Café\" e \"cafés\")."
            )
            HelpStep(
                number = "3",
                title = "Ajuste quantidade ou adicione outro valor",
                description = "Use os botões − e + direto no card para o mesmo preço, ou toque no card e em \"+ Outro valor\" para preços diferentes."
            )
            HelpStep(
                number = "4",
                title = "Reorganize do seu jeito",
                description = "Segure e arraste qualquer item para cima ou para baixo. A ordem fica salva automaticamente."
            )
            HelpStep(
                number = "5",
                title = "Salvar no histórico vs. Limpar",
                description = "Use \"Nova lista\" nos 3 pontinhos para guardar a lista atual no Histórico e começar outra. \"Limpar lista\" apenas descarta os itens atuais."
            )
        }
    }
}

@Composable
private fun HelpStep(
    number: String,
    title: String,
    description: String
) {
    val colors = SomouThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(colors.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.onAccentSoft
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySheet(
    onDismiss: () -> Unit
) {
    val colors = SomouThemeTokens.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceElevated,
        contentColor = colors.textPrimary,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = colors.accent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Política de Privacidade",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.accentSoft.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WifiOff,
                        contentDescription = null,
                        tint = colors.onAccentSoft,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "O Somou? funciona 100% offline e não pede permissão de internet.",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = colors.onAccentSoft
                    )
                }
            }

            HorizontalDivider(color = colors.outline, thickness = 0.7.dp)

            PrivacySection(
                title = "Nenhum dado coletado",
                body = "Não exigimos cadastro, login, e-mail, localização ou qualquer dado pessoal. Também não usamos rastreadores, anúncios ou analytics de terceiros."
            )
            PrivacySection(
                title = "Armazenamento apenas no seu aparelho",
                body = "Suas listas, histórico e preferências de tema ficam salvos localmente no banco de dados permanente do app, exclusivamente no seu celular."
            )
            PrivacySection(
                title = "Você no controle",
                body = "Você pode limpar a lista atual ou apagar qualquer item do histórico quando quiser. Desinstalar o app remove todos os dados locais."
            )
        }
    }
}

@Composable
private fun PrivacySection(
    title: String,
    body: String
) {
    val colors = SomouThemeTokens.colors
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodySmall,
            color = colors.textSecondary
        )
    }
}
