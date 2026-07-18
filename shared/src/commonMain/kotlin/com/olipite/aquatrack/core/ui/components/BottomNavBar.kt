package com.olipite.aquatrack.core.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import com.olipite.aquatrack.core.navigation.TopLevelDestination
import com.olipite.aquatrack.core.ui.theme.AquaTrackTheme
import com.olipite.aquatrack.core.ui.theme.DoodleDefaults
import com.olipite.aquatrack.core.ui.theme.doodleBorder
import com.olipite.aquatrack.core.ui.theme.doodleShadow
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.resources.vectorResource
import kotlin.reflect.KClass

/**
 * Barra de navegación inferior (ficha `design/common/common_barra_navegacion.md`).
 *
 * Componente **stateless**: recibe los destinos, un predicado de selección y una lambda de
 * navegación. No conoce el `NavController` ni la lógica de navegación (esa vive en
 * `AquaTrackScaffold`). Estética 100% desde el theme (contenedor tipo nota con borde de
 * rotulador, sombra-sketch y radio doodle).
 *
 * El destino activo se resalta con una píldora de acento que **se desliza** de una pestaña a
 * otra (en vez de aparecer/desaparecer de golpe): cada ítem reporta su posición real tras el
 * layout con [onGloballyPositioned], y la píldora anima su offset/ancho hacia esa posición con
 * el spring "casero" de [DoodleDefaults.navPillSpring].
 *
 * @param isSelected true si el destino es el activo (única selección a la vez).
 * @param onSelect   se invoca al pulsar un destino.
 */
@Composable
fun BottomNavBar(
    items: List<TopLevelDestination>,
    isSelected: (TopLevelDestination) -> Boolean,
    onSelect: (TopLevelDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val colors = AquaTrackTheme.colors
    val shape = AquaTrackTheme.shapes.doodle
    val pillShape = AquaTrackTheme.shapes.pill
    val density = LocalDensity.current

    val activeItem = items.firstOrNull(isSelected)
    var contentCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val tabBounds = remember { mutableStateMapOf<KClass<*>, Rect>() }
    val activeBounds = activeItem?.let { tabBounds[it.routeClass] }

    val pillX by animateDpAsState(
        targetValue = activeBounds?.let { with(density) { it.left.toDp() } } ?: 0.dp,
        animationSpec = DoodleDefaults.navPillSpring(),
        label = "navPillX",
    )
    val pillWidth by animateDpAsState(
        targetValue = activeBounds?.let { with(density) { it.width.toDp() } } ?: 0.dp,
        animationSpec = DoodleDefaults.navPillSpring(),
        label = "navPillWidth",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.s2, vertical = spacing.s1),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .doodleShadow(shape)
                .background(colors.surface, shape)
                .doodleBorder(shape)
                .padding(horizontal = spacing.s2, vertical = spacing.s1),
        ) {
            // Anclaje de coordenadas y de ancho disponible: el mismo marco de referencia sirve
            // para (a) la píldora flotante y los `boundsInParent` de cada pestaña (hijos directos
            // de este contenedor, sin padding propio, para que sus posiciones sean directamente
            // comparables) y (b) `maxWidth`, el ancho real disponible tras los paddings de los
            // Box exteriores ("nota" + "surface"), que se usa a continuación para acotar
            // dinámicamente la etiqueta del ítem activo (ver `labelMaxWidth` más abajo).
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { contentCoordinates = it },
            ) {
                // Presupuesto de ancho por contenido (ficha `common_barra_navegacion.md`,
                // sección "Reparto de ancho por contenido"): el límite de la etiqueta activa se
                // calcula en tiempo real a partir de `maxWidth` (aquí, gracias a
                // BoxWithConstraints), no con una constante fija. Esto convierte el "nunca
                // desborda" en una identidad aritmética: la suma de anchos de los 5 ítems
                // (4 inactivos + 1 activo con `labelMaxWidth`) es por construcción <= maxWidth.
                val inactiveItemWidth = DoodleDefaults.navIconSize + spacing.s1 * 2
                val activeItemWidthWithoutLabel = DoodleDefaults.navIconSize + spacing.s1 + spacing.s1 * 2
                val inactiveCount = (items.size - 1).coerceAtLeast(0)
                val labelMaxWidth = (maxWidth - activeItemWidthWithoutLabel - inactiveItemWidth * inactiveCount)
                    .coerceAtLeast(0.dp)

                if (activeBounds != null) {
                    Box(
                        modifier = Modifier
                            .offset(x = pillX, y = with(density) { activeBounds.top.toDp() })
                            .size(width = pillWidth, height = with(density) { activeBounds.height.toDp() })
                            .doodleShadow(pillShape)
                            .background(colors.accent, pillShape)
                            .doodleBorder(pillShape),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    // SpaceBetween (no weight/slots iguales): cada ítem mide su ancho intrínseco
                    // (icono solo si inactivo, icono+etiqueta si es el activo) y el Row solo
                    // reparte el espacio SOBRANTE entre ellos, como en la referencia visual (la
                    // pestaña activa es más ancha, las inactivas quedan compactas). Así
                    // `tabBounds` (alimentado por el onGloballyPositioned de cada ítem) refleja
                    // el ancho real del contenido y la píldora se ajusta a él, no a un slot fijo.
                    // El ancho intrínseco del ítem activo está acotado por `labelMaxWidth`
                    // (calculado arriba con BoxWithConstraints), así que el ancho total de la Row
                    // nunca puede superar `maxWidth` aunque el reparto sea por contenido.
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEach { item ->
                        BottomNavItem(
                            item = item,
                            selected = activeItem?.routeClass == item.routeClass,
                            onClick = { onSelect(item) },
                            labelMaxWidth = labelMaxWidth,
                            modifier = Modifier.onGloballyPositioned { coordinates ->
                                contentCoordinates?.let { container ->
                                    val topLeft = container.localPositionOf(coordinates, Offset.Zero)
                                    tabBounds[item.routeClass] = Rect(topLeft, coordinates.size.toSize())
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Ítem individual de la barra. Solo pinta su icono (+ etiqueta si está activo); el fondo de
 * píldora del destino activo lo dibuja `BottomNavBar` como capa flotante independiente (así
 * puede deslizarse entre ítems en vez de aparecer/desaparecer con cada uno).
 */
@Composable
private fun BottomNavItem(
    item: TopLevelDestination,
    selected: Boolean,
    onClick: () -> Unit,
    labelMaxWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val spacing = AquaTrackTheme.spacing
    val colors = AquaTrackTheme.colors
    val label = stringResource(item.labelRes)
    val interactionSource = remember { MutableInteractionSource() }
    val iconTint by animateColorAsState(
        targetValue = if (selected) colors.background else colors.ink,
        label = "navIconTint",
    )

    // Semántica de accesibilidad: un solo nodo con la etiqueta legible y el estado seleccionado,
    // ocultando el icono decorativo del lector de pantalla (clearAndSetSemantics más abajo).
    Row(
        modifier = modifier
            .heightIn(min = DoodleDefaults.minTouchTarget)
            .widthIn(min = DoodleDefaults.minTouchTarget)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            // spacing.s1 (no s2): con ancho intrínseco por ítem (sin weight/slots iguales), el
            // padding grande de s2 en los 5 ítems podía sumar más que el ancho de pantalla en el
            // peor caso (etiqueta "Mis Tiempos" activa en un móvil estrecho). s1 recorta 16dp del
            // total sin afectar al resto de la estética del ítem. Este mismo valor de padding es
            // el que `BottomNavBar` usa para calcular `labelMaxWidth`, así que ambos deben
            // mantenerse en sincronía si se cambia el padding aquí.
            .padding(horizontal = spacing.s1, vertical = spacing.s1)
            .clearAndSetSemantics {
                contentDescription = label
                this.selected = selected
            },
        horizontalArrangement = Arrangement.spacedBy(spacing.s1, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = vectorResource(item.iconRes),
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(DoodleDefaults.navIconSize),
        )
        AnimatedVisibility(
            visible = selected,
            enter = fadeIn() + expandHorizontally(),
            exit = fadeOut() + shrinkHorizontally(),
        ) {
            Text(
                text = label,
                // handAccentSmall (no handAccent): mismo token "hand" de DESIGN.md pero en su
                // variante pequeña (17sp vs 24sp), ya usada para otras etiquetas de pestaña
                // (p. ej. TeamTabs), para maximizar el presupuesto de ancho disponible.
                style = AquaTrackTheme.doodleType.handAccentSmall,
                color = colors.background,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                // `labelMaxWidth` es un límite DURO y calculado en tiempo real por
                // `BottomNavBar` (BoxWithConstraints): ancho disponible del contenedor menos el
                // espacio reservado a los 4 iconos inactivos y al icono/gap/padding del propio
                // ítem activo. No es una estimación con valores de referencia fijos: es la
                // cantidad exacta de espacio que puede ocupar la etiqueta sin que la suma total
                // de los 5 ítems supere el ancho real disponible. Por eso `TextOverflow.Ellipsis`
                // aquí SÍ puede activarse cuando corresponde (antes, sin este `widthIn`, el Text
                // se medía a su ancho natural y el Ellipsis nunca llegaba a dispararse).
                modifier = Modifier.widthIn(max = labelMaxWidth),
            )
        }
    }
}
