package com.ilmer.shellscreen

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class MainActivity : AppCompatActivity() {

    private lateinit var rootLayout: FrameLayout
    private lateinit var marcoGlassPantalla: View
    private lateinit var marcoRelojCircular: FrameLayout
    private lateinit var contenedorRectanguloApps: LinearLayout
    private lateinit var barraAccionesInferior: LinearLayout
    private lateinit var btnToggleTodasApps: ImageView
    private lateinit var btnIconConfig: ImageView
    private lateinit var btnBuscarLupa: ImageView
    private lateinit var txtBateria: TextView
    private lateinit var contenedorReloj: LinearLayout
    private lateinit var txtRelojWidget: View
    private lateinit var contenedorFavoritas: LinearLayout
    private lateinit var txtFechaWidget: TextView
    private lateinit var contenedorBuscador: LinearLayout
    private lateinit var layoutListaApps: LinearLayout
    private lateinit var inputTerminal: EditText

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var runnableFecha: Runnable

    private var textoIngresado = ""
    private var mostrarTodasManual = false
    private var buscadorAbierto = false

    private var colorFondo = "#000000"
    private var colorTexto = "#00FF00"
    private var colorWidget = "#FFFFFF"
    private var estiloIconos = "corescreen"
    private var tamanoIconoFavoritoDp = 64
    private var tamanoIconoVisiblesDp = 40
    private var modoVistaApps = "lista"
    private var columnasCuadricula = 3
    private var usarFondoIcono = true
    private var colorFondoIcono = "#161B24"
    private var radioFondoIconoDp = 12
    private var colorTextoIcono = "#FFFFFF"
    private var tipoFondo = "solido"
    private var rutaImagenFondo = ""
    private var oscurecerImagen = 45
    private var coloresDegradado = "#000000, #111827"
    private var tipoReloj = "digital"
    private var buscarEnTodas = false
    private var appsFavoritas = setOf<String>()
    private var appsPantalla = setOf<String>()
    private var todasLasAppsInstaladas = mapOf<String, AppEntry>()

    private val paquetesConNotificacion = mutableSetOf<String>()

    private data class AppEntry(
        val packageName: String,
        val rawIcon: Drawable,
        val foregroundIcon: Drawable
    )

    private var tamanoFuenteListas = 14f
    private lateinit var fuenteJakartaRegular: Typeface
    private lateinit var familiaFuente: Typeface

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent?.let {
                val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                if (level != -1 && scale != -1) {
                    txtBateria.text = "${(level * 100) / scale}%"
                }
            }
        }
    }

    private val notificacionesReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_NOTIFICACIONES_ACTUALIZADAS) {
                val activos = intent.getStringArrayListExtra(EXTRA_PAQUETES_ACTIVOS) ?: arrayListOf()
                paquetesConNotificacion.clear()
                paquetesConNotificacion.addAll(activos)
                renderizarBarraFavoritas()
                actualizarListaApps(textoIngresado)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fuenteJakartaRegular = ResourcesCompat.getFont(this, R.font.plus_jakarta_regular) ?: Typeface.SANS_SERIF
        familiaFuente = fuenteJakartaRegular

        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                        View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                        View.SYSTEM_UI_FLAG_FULLSCREEN
                )
        setContentView(R.layout.activity_main)

        rootLayout = findViewById(R.id.rootLayout)
        marcoGlassPantalla = findViewById(R.id.marcoGlassPantalla)
        marcoRelojCircular = findViewById(R.id.marcoRelojCircular)
        contenedorRectanguloApps = findViewById(R.id.contenedorRectanguloApps)
        barraAccionesInferior = findViewById(R.id.barraAccionesInferior)
        btnToggleTodasApps = findViewById(R.id.btnToggleTodasApps)
        btnIconConfig = findViewById(R.id.btnIconConfig)
        btnBuscarLupa = findViewById(R.id.btnBuscarLupa)
        txtBateria = findViewById(R.id.txtBateria)
        contenedorReloj = findViewById(R.id.contenedorReloj)
        txtRelojWidget = findViewById(R.id.txtRelojWidget)
        contenedorFavoritas = findViewById(R.id.contenedorFavoritas)
        txtFechaWidget = findViewById(R.id.txtFechaWidget)
        contenedorBuscador = findViewById(R.id.contenedorBuscador)
        layoutListaApps = findViewById(R.id.layoutListaApps)
        inputTerminal = findViewById(R.id.inputTerminal)

        cargarAppsInstaladas()
        iniciarFechaEnVivo()
        configurarBuscador()

        btnToggleTodasApps.setOnClickListener {
            mostrarTodasManual = !mostrarTodasManual
            actualizarIconoOjo()
            actualizarListaApps(textoIngresado)
        }

        btnBuscarLupa.setOnClickListener {
            if (buscadorAbierto) {
                cerrarBuscadorAcordeon(animado = true)
            } else {
                abrirBuscadorAcordeonSinTeclado()
            }
        }

        btnIconConfig.setOnClickListener {
            startActivity(Intent(this, ConfigActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val filtroNotif = IntentFilter(ACTION_NOTIFICACIONES_ACTUALIZADAS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(notificacionesReceiver, filtroNotif, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("DEPRECATION")
            registerReceiver(notificacionesReceiver, filtroNotif)
        }
        cerrarBuscadorAcordeon(animado = false)
        cargarAppsInstaladas()
        cargarConfiguraciones()
        solicitarSincronizacionNotificaciones()
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(batteryReceiver)
        } catch (_: Exception) {
        }
        try {
            unregisterReceiver(notificacionesReceiver)
        } catch (_: Exception) {
        }
    }

    private fun solicitarSincronizacionNotificaciones() {
        if (!tieneAccesoNotificaciones()) return
        val solicitud = Intent(NotificacionListenerService.ACTION_SOLICITAR_NOTIFICACIONES).apply {
            setPackage(packageName)
        }
        sendBroadcast(solicitud)
    }

    private fun tieneAccesoNotificaciones(): Boolean {
        val cn = ComponentName(this, NotificacionListenerService::class.java)
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners") ?: return false
        return flat.contains(cn.flattenToString()) || flat.contains(packageName)
    }

    private fun tieneNotificacionActiva(nombreApp: String): Boolean {
        val paquete = todasLasAppsInstaladas[nombreApp]?.packageName ?: return false
        return paquetesConNotificacion.contains(paquete)
    }

    private fun crearPuntitoNotificacion(colorPunto: Int): View {
        val tamano = dpToPx(10)
        return View(this).apply {
            layoutParams = FrameLayout.LayoutParams(tamano, tamano, Gravity.TOP or Gravity.END).apply {
                topMargin = 0
                marginEnd = 0
            }
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(colorPunto)
                setStroke(dpToPx(2).coerceAtLeast(2), Color.BLACK)
            }
        }
    }

    private fun mostrarMenuContextualApp(nombreApp: String) {
        val entry = todasLasAppsInstaladas[nombreApp] ?: return
        val opciones = mutableListOf(
            getString(R.string.menu_info_app),
            getString(R.string.menu_desinstalar_app)
        )
        if (!tieneAccesoNotificaciones()) {
            opciones.add(getString(R.string.menu_activar_notificaciones))
        }

        AlertDialog.Builder(this)
            .setTitle(nombreApp)
            .setItems(opciones.toTypedArray()) { _, which ->
                when (which) {
                    0 -> abrirInfoAplicacion(entry.packageName)
                    1 -> solicitarDesinstalarAplicacion(entry.packageName)
                    2 -> abrirAjustesAccesoNotificaciones()
                }
            }
            .show()
    }

    private fun abrirAjustesAccesoNotificaciones() {
        try {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.msg_error_abrir), Toast.LENGTH_SHORT).show()
        }
    }

    private fun abrirInfoAplicacion(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, getString(R.string.msg_error_abrir), Toast.LENGTH_SHORT).show()
        }
    }

    private fun solicitarDesinstalarAplicacion(packageName: String) {
        try {
            @Suppress("DEPRECATION")
            val intent = Intent(Intent.ACTION_UNINSTALL_PACKAGE).apply {
                data = Uri.parse("package:$packageName")
                putExtra(Intent.EXTRA_RETURN_RESULT, true)
            }
            startActivity(intent)
        } catch (_: Exception) {
            abrirInfoAplicacion(packageName)
        }
    }

    private fun abrirBuscadorAcordeonSinTeclado() {
        buscadorAbierto = true
        val altoObjetivo = dpToPx(48)

        inputTerminal.clearFocus()
        rootLayout.requestFocus()
        ocultarTeclado()

        contenedorBuscador.alpha = 0f
        contenedorBuscador.layoutParams = (contenedorBuscador.layoutParams as LinearLayout.LayoutParams).apply {
            height = 0
        }
        contenedorBuscador.visibility = View.VISIBLE

        ValueAnimator.ofInt(0, altoObjetivo).apply {
            duration = 220L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val valor = anim.animatedValue as Int
                val lp = contenedorBuscador.layoutParams as LinearLayout.LayoutParams
                lp.height = valor
                contenedorBuscador.layoutParams = lp
                contenedorBuscador.alpha = valor.toFloat() / altoObjetivo.toFloat()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    inputTerminal.clearFocus()
                    rootLayout.requestFocus()
                    ocultarTeclado()
                }
            })
            start()
        }
    }

    private fun cerrarBuscadorAcordeon(animado: Boolean) {
        buscadorAbierto = false
        textoIngresado = ""
        inputTerminal.setText("")
        inputTerminal.clearFocus()
        rootLayout.requestFocus()
        ocultarTeclado()

        if (!animado || contenedorBuscador.visibility != View.VISIBLE) {
            contenedorBuscador.visibility = View.GONE
            val lp = contenedorBuscador.layoutParams as LinearLayout.LayoutParams
            lp.height = dpToPx(48)
            contenedorBuscador.layoutParams = lp
            contenedorBuscador.alpha = 1f
            return
        }

        val altoInicial = contenedorBuscador.height.coerceAtLeast(dpToPx(48))
        ValueAnimator.ofInt(altoInicial, 0).apply {
            duration = 180L
            interpolator = DecelerateInterpolator()
            addUpdateListener { anim ->
                val valor = anim.animatedValue as Int
                val lp = contenedorBuscador.layoutParams as LinearLayout.LayoutParams
                lp.height = valor
                contenedorBuscador.layoutParams = lp
                contenedorBuscador.alpha = valor.toFloat() / altoInicial.toFloat()
            }
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    contenedorBuscador.visibility = View.GONE
                    val lp = contenedorBuscador.layoutParams as LinearLayout.LayoutParams
                    lp.height = dpToPx(48)
                    contenedorBuscador.layoutParams = lp
                    contenedorBuscador.alpha = 1f
                }
            })
            start()
        }
    }

    private fun ocultarTeclado() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(inputTerminal.windowToken, 0)
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    private fun dpToPxFloat(dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            resources.displayMetrics
        )
    }

    private fun colorTenueWidget(colorWidgetBase: Int): Int {
        return Color.argb(
            180,
            Color.red(colorWidgetBase),
            Color.green(colorWidgetBase),
            Color.blue(colorWidgetBase)
        )
    }

    private fun crearDrawableOjo(abierto: Boolean, color: Int): Drawable {
        val size = dpToPx(21)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = dpToPx(2).toFloat().coerceAtLeast(2f)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        val cx = size / 2f
        val cy = size / 2f
        val rx = size * 0.42f
        val ry = size * 0.25f

        val path = Path().apply {
            moveTo(cx - rx, cy)
            quadTo(cx, cy - ry * 1.45f, cx + rx, cy)
            quadTo(cx, cy + ry * 1.45f, cx - rx, cy)
            close()
        }
        canvas.drawPath(path, paint)

        val pupila = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, size * 0.095f, pupila)

        if (!abierto) {
            canvas.drawLine(cx - rx * 0.85f, cy - ry * 1.35f, cx + rx * 0.85f, cy + ry * 1.35f, paint)
        }

        return BitmapDrawable(resources, bmp)
    }

    private fun actualizarIconoOjo() {
        val colorWidgetParsed = try {
            Color.parseColor(colorWidget)
        } catch (_: Exception) {
            Color.WHITE
        }
        val colorIcono = if (mostrarTodasManual) colorWidgetParsed else colorTenueWidget(colorWidgetParsed)
        btnToggleTodasApps.setImageDrawable(crearDrawableOjo(abierto = mostrarTodasManual, color = colorIcono))
    }

    private fun crearDrawableLupa(color: Int): Drawable {
        val size = dpToPx(20)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = dpToPx(2).toFloat().coerceAtLeast(2f)
            strokeCap = Paint.Cap.ROUND
        }
        val radio = size * 0.30f
        val cx = size * 0.42f
        val cy = size * 0.42f
        canvas.drawCircle(cx, cy, radio, paint)

        val inicioMango = radio * 0.707f
        val x1 = cx + inicioMango
        val y1 = cy + inicioMango
        val x2 = size * 0.84f
        val y2 = size * 0.84f
        canvas.drawLine(x1, y1, x2, y2, paint)

        return BitmapDrawable(resources, bmp)
    }

    private fun crearDrawableAjustes(color: Int): Drawable {
        val size = dpToPx(20)
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val cx = size / 2f
        val cy = size / 2f

        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = dpToPx(2).toFloat().coerceAtLeast(2f)
            strokeJoin = Paint.Join.ROUND
            strokeCap = Paint.Cap.ROUND
        }

        val dientes = 8
        val radioValle = size * 0.31f
        val radioPunta = size * 0.41f
        val paso = (Math.PI * 2.0) / dientes
        val path = Path()

        for (i in 0 until dientes) {
            val a0 = i * paso
            val a1 = a0 + paso * 0.22
            val a2 = a0 + paso * 0.32
            val a3 = a0 + paso * 0.68
            val a4 = a0 + paso * 0.78

            val p0x = (cx + cos(a0) * radioValle).toFloat()
            val p0y = (cy + sin(a0) * radioValle).toFloat()
            if (i == 0) path.moveTo(p0x, p0y) else path.lineTo(p0x, p0y)

            path.lineTo((cx + cos(a1) * radioValle).toFloat(), (cy + sin(a1) * radioValle).toFloat())
            path.lineTo((cx + cos(a2) * radioPunta).toFloat(), (cy + sin(a2) * radioPunta).toFloat())
            path.lineTo((cx + cos(a3) * radioPunta).toFloat(), (cy + sin(a3) * radioPunta).toFloat())
            path.lineTo((cx + cos(a4) * radioValle).toFloat(), (cy + sin(a4) * radioValle).toFloat())
        }
        path.close()
        canvas.drawPath(path, stroke)

        canvas.drawCircle(cx, cy, size * 0.13f, stroke)
        return BitmapDrawable(resources, bmp)
    }

    private fun crearDrawableFondoImagen(ruta: String, porcentajeOscurecer: Int, colorRespaldo: Int): Drawable? {
        if (ruta.isBlank()) return null
        val archivo = File(ruta)
        if (!archivo.exists()) return null

        val original = BitmapFactory.decodeFile(archivo.absolutePath) ?: return null
        val metrics = resources.displayMetrics
        val anchoDestino = max(1, metrics.widthPixels)
        val altoDestino = max(1, metrics.heightPixels)

        val resultado = Bitmap.createBitmap(anchoDestino, altoDestino, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(resultado)
        canvas.drawColor(colorRespaldo)

        val scale = max(
            anchoDestino.toFloat() / original.width.toFloat(),
            altoDestino.toFloat() / original.height.toFloat()
        )
        val scaledW = original.width * scale
        val scaledH = original.height * scale
        val left = (anchoDestino - scaledW) / 2f
        val top = (altoDestino - scaledH) / 2f
        val dstRect = Rect(
            left.toInt(),
            top.toInt(),
            (left + scaledW).toInt(),
            (top + scaledH).toInt()
        )

        canvas.drawBitmap(original, null, dstRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        original.recycle()

        val alphaOverlay = ((porcentajeOscurecer.coerceIn(0, 90) / 100f) * 255f).toInt().coerceIn(0, 255)
        if (alphaOverlay > 0) {
            canvas.drawColor(Color.argb(alphaOverlay, 0, 0, 0))
        }

        return BitmapDrawable(resources, resultado)
    }

    private fun crearDrawableDegradado(coloresTexto: String, colorRespaldo: Int): Drawable {
        val listaColors = coloresTexto.split(",")
            .mapNotNull { parte ->
                val limpio = parte.trim()
                if (limpio.isEmpty()) null else try {
                    Color.parseColor(limpio)
                } catch (_: Exception) {
                    null
                }
            }

        if (listaColors.size !in 2..3) {
            return GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                setColor(colorRespaldo)
            }
        }

        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            listaColors.toIntArray()
        ).apply {
            shape = GradientDrawable.RECTANGLE
        }
    }

    private fun cargarAppsInstaladas() {
        val pm = packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
        val resolveInfos = pm.queryIntentActivities(mainIntent, 0)

        val mapaTemporal = mutableMapOf<String, AppEntry>()
        for (info in resolveInfos) {
            val nombre = info.loadLabel(pm).toString()
            val paquete = info.activityInfo.packageName
            val rawIcon = info.loadIcon(pm)

            val foregroundIcon = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && rawIcon is AdaptiveIconDrawable) {
                rawIcon.foreground ?: rawIcon
            } else {
                rawIcon
            }

            mapaTemporal[nombre] = AppEntry(
                packageName = paquete,
                rawIcon = rawIcon,
                foregroundIcon = foregroundIcon
            )
        }
        todasLasAppsInstaladas = mapaTemporal.toSortedMap(String.CASE_INSENSITIVE_ORDER)
    }

    private fun normalizarTamanoUniforme(
        source: Drawable?,
        targetPx: Int,
        recortarPaddingTransparente: Boolean
    ): Drawable? {
        if (source == null || targetPx <= 0) return null

        val renderSize = max(128, targetPx * 2)
        val bmp = Bitmap.createBitmap(renderSize, renderSize, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val drawableCopia = source.constantState?.newDrawable()?.mutate() ?: source
        drawableCopia.setBounds(0, 0, renderSize, renderSize)
        drawableCopia.draw(canvas)

        if (!recortarPaddingTransparente) {
            val escalado = Bitmap.createScaledBitmap(bmp, targetPx, targetPx, true)
            bmp.recycle()
            return BitmapDrawable(resources, escalado)
        }

        val pixels = IntArray(renderSize * renderSize)
        bmp.getPixels(pixels, 0, renderSize, 0, 0, renderSize, renderSize)

        var minX = renderSize
        var minY = renderSize
        var maxX = -1
        var maxY = -1

        for (y in 0 until renderSize) {
            val row = y * renderSize
            for (x in 0 until renderSize) {
                if (Color.alpha(pixels[row + x]) > 20) {
                    if (x < minX) minX = x
                    if (y < minY) minY = y
                    if (x > maxX) maxX = x
                    if (y > maxY) maxY = y
                }
            }
        }

        if (maxX <= minX || maxY <= minY) {
            val escalado = Bitmap.createScaledBitmap(bmp, targetPx, targetPx, true)
            bmp.recycle()
            return BitmapDrawable(resources, escalado)
        }

        val cropW = maxX - minX + 1
        val cropH = maxY - minY + 1
        val recortado = Bitmap.createBitmap(bmp, minX, minY, cropW, cropH)
        bmp.recycle()

        val resultado = Bitmap.createBitmap(targetPx, targetPx, Bitmap.Config.ARGB_8888)
        val resCanvas = Canvas(resultado)

        val cajaUtil = targetPx * 0.88f
        val escala = min(cajaUtil / cropW.toFloat(), cajaUtil / cropH.toFloat())
        val drawW = cropW * escala
        val drawH = cropH * escala
        val left = (targetPx - drawW) / 2f
        val top = (targetPx - drawH) / 2f
        val dst = Rect(left.toInt(), top.toInt(), (left + drawW).toInt(), (top + drawH).toInt())

        resCanvas.drawBitmap(recortado, null, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        recortado.recycle()

        return BitmapDrawable(resources, resultado)
    }

    private fun prepararIconoSegunEstilo(entry: AppEntry?, colorDestino: Int, tamanoPx: Int): Drawable? {
        if (entry == null || estiloIconos == "ocultar") return null
        return when (estiloIconos) {
            "android" -> normalizarTamanoUniforme(
                source = entry.rawIcon,
                targetPx = tamanoPx,
                recortarPaddingTransparente = false
            )
            "original" -> normalizarTamanoUniforme(
                source = entry.foregroundIcon,
                targetPx = tamanoPx,
                recortarPaddingTransparente = true
            )
            else -> {
                val estilizado = crearIconoColorTexto(entry.foregroundIcon, colorDestino)
                normalizarTamanoUniforme(
                    source = estilizado,
                    targetPx = tamanoPx,
                    recortarPaddingTransparente = true
                )
            }
        }
    }

    private fun crearIconoColorTexto(source: Drawable?, colorDestino: Int): Drawable? {
        if (source == null) return null

        val size = 128
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val drawableCopia = source.constantState?.newDrawable()?.mutate() ?: source
        drawableCopia.setBounds(0, 0, size, size)
        drawableCopia.draw(canvas)

        val totalPixeles = size * size
        val pixels = IntArray(totalPixeles)
        bmp.getPixels(pixels, 0, size, 0, 0, size, size)

        var opacos = 0
        var sumaLum = 0.0
        for (p in pixels) {
            val a = Color.alpha(p)
            if (a > 30) {
                opacos++
                val lum = 0.2126 * Color.red(p) + 0.7152 * Color.green(p) + 0.0722 * Color.blue(p)
                sumaLum += lum
            }
        }

        if (opacos == 0) {
            bmp.recycle()
            return null
        }

        val lumPromedio = (sumaLum / opacos).toFloat()

        val esBloqueSolido = opacos > totalPixeles * 0.65f
        if (esBloqueSolido) {
            val colorFondoBloque = bmp.getPixel(size / 2, 4)
            val rBg = Color.red(colorFondoBloque)
            val gBg = Color.green(colorFondoBloque)
            val bBg = Color.blue(colorFondoBloque)
            val tolerancia = 36

            for (i in pixels.indices) {
                val p = pixels[i]
                if (Color.alpha(p) > 30) {
                    val dr = abs(Color.red(p) - rBg)
                    val dg = abs(Color.green(p) - gBg)
                    val db = abs(Color.blue(p) - bBg)
                    if (dr <= tolerancia && dg <= tolerancia && db <= tolerancia) {
                        pixels[i] = Color.TRANSPARENT
                    }
                }
            }
        }

        var sumaDiffVecinos = 0.0
        var muestrasVecinos = 0
        for (y in 1 until size - 1) {
            val rowOffset = y * size
            for (x in 1 until size - 1) {
                val idx = rowOffset + x
                val p = pixels[idx]
                if (Color.alpha(p) <= 30) continue

                val lumC = 0.2126f * Color.red(p) + 0.7152f * Color.green(p) + 0.0722f * Color.blue(p)
                val pDer = pixels[idx + 1]
                val pAbajo = pixels[idx + size]

                if (Color.alpha(pDer) > 30) {
                    val lumD = 0.2126f * Color.red(pDer) + 0.7152f * Color.green(pDer) + 0.0722f * Color.blue(pDer)
                    sumaDiffVecinos += abs(lumC - lumD)
                    muestrasVecinos++
                }
                if (Color.alpha(pAbajo) > 30) {
                    val lumA = 0.2126f * Color.red(pAbajo) + 0.7152f * Color.green(pAbajo) + 0.0722f * Color.blue(pAbajo)
                    sumaDiffVecinos += abs(lumC - lumA)
                    muestrasVecinos++
                }
            }
        }

        val gradientePromedio = if (muestrasVecinos > 0) (sumaDiffVecinos / muestrasVecinos).toFloat() else 0f
        val variacionRelativa = (gradientePromedio / 22f).coerceIn(0f, 1f)
        val pisoBase = 0.80f - (variacionRelativa * 0.38f)
        val rangoRealce = 1.0f - pisoBase

        val rOut = Color.red(colorDestino)
        val gOut = Color.green(colorDestino)
        val bOut = Color.blue(colorDestino)

        val salida = IntArray(totalPixeles)
        for (i in pixels.indices) {
            val p = pixels[i]
            val a = Color.alpha(p)
            if (a <= 15) {
                salida[i] = Color.TRANSPARENT
                continue
            }

            val x = i % size
            val y = i / size
            val r = Color.red(p)
            val g = Color.green(p)
            val b = Color.blue(p)
            val lum = 0.2126f * r + 0.7152f * g + 0.0722f * b
            val maxC = max(r, max(g, b)).toFloat()
            val minC = min(r, min(g, b)).toFloat()
            val sat = if (maxC > 0f) (maxC - minC) / maxC else 0f

            var bordeLocal = 0f
            if (x + 1 < size) {
                val pDer = pixels[i + 1]
                if (Color.alpha(pDer) > 30) {
                    val lumD = 0.2126f * Color.red(pDer) + 0.7152f * Color.green(pDer) + 0.0722f * Color.blue(pDer)
                    bordeLocal = max(bordeLocal, abs(lum - lumD) / 85f)
                }
            }
            if (y + 1 < size) {
                val pAbajo = pixels[i + size]
                if (Color.alpha(pAbajo) > 30) {
                    val lumA = 0.2126f * Color.red(pAbajo) + 0.7152f * Color.green(pAbajo) + 0.0722f * Color.blue(pAbajo)
                    bordeLocal = max(bordeLocal, abs(lum - lumA) / 85f)
                }
            }

            val diffLum = abs(lum - lumPromedio) / 220f
            val detalleScore = ((bordeLocal * 1.15f) + (diffLum * 0.95f) + (sat * 0.45f)).coerceIn(0f, 1f)

            val factorTono = pisoBase + (detalleScore * rangoRealce)
            val alphaFinal = ((a / 255f) * factorTono * 255f).toInt().coerceIn(0, 255)

            salida[i] = Color.argb(alphaFinal, rOut, gOut, bOut)
        }

        val resultado = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        resultado.setPixels(salida, 0, size, 0, 0, size, size)
        bmp.recycle()

        return BitmapDrawable(resources, resultado)
    }

    private fun abrirApp(nombreApp: String) {
        val paquete = todasLasAppsInstaladas[nombreApp]?.packageName
        if (paquete != null) {
            val intent = packageManager.getLaunchIntentForPackage(paquete)
            if (intent != null) {
                startActivity(intent)
                cerrarBuscadorAcordeon(animado = false)
            } else {
                Toast.makeText(this, getString(R.string.msg_error_abrir), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cargarConfiguraciones() {
        val prefs = getSharedPreferences("ShellScreenPrefs", Context.MODE_PRIVATE)
        colorFondo = prefs.getString("colorFondo", "#000000") ?: "#000000"
        colorTexto = prefs.getString("colorTexto", "#00FF00") ?: "#00FF00"
        colorWidget = prefs.getString("colorWidget", "#FFFFFF") ?: "#FFFFFF"
        estiloIconos = prefs.getString("estiloIconos", "corescreen") ?: "corescreen"
        tamanoIconoFavoritoDp = prefs.getInt("tamanoIconoFavorito", 64).coerceIn(24, 160)
        tamanoIconoVisiblesDp = prefs.getInt("tamanoIconoVisibles", 40).coerceIn(16, 120)
        modoVistaApps = prefs.getString("modoVistaApps", "lista") ?: "lista"
        columnasCuadricula = prefs.getInt("columnasCuadricula", 3).coerceIn(2, 6)
        usarFondoIcono = prefs.getBoolean("usarFondoIcono", true)
        colorFondoIcono = prefs.getString("colorFondoIcono", "#161B24") ?: "#161B24"
        radioFondoIconoDp = prefs.getInt("radioFondoIcono", 12).coerceIn(0, 32)
        colorTextoIcono = prefs.getString("colorTextoIcono", "#FFFFFF") ?: "#FFFFFF"
        tipoFondo = prefs.getString("tipoFondo", "solido") ?: "solido"
        rutaImagenFondo = prefs.getString("rutaImagenFondo", "") ?: ""
        oscurecerImagen = prefs.getInt("oscurecerImagen", 45).coerceIn(0, 90)
        coloresDegradado = prefs.getString("coloresDegradado", "#000000, #111827") ?: "#000000, #111827"
        tipoReloj = prefs.getString("tipoReloj", "digital") ?: "digital"
        buscarEnTodas = prefs.getBoolean("buscarEnTodas", false)
        appsFavoritas = prefs.getStringSet("appsFavoritas", setOf()) ?: setOf()
        appsPantalla = prefs.getStringSet("appsPantalla", setOf()) ?: setOf()

        tamanoFuenteListas = prefs.getFloat("tamanoFuente", 14f)
        familiaFuente = when (prefs.getString("tipoFuente", "jakarta")) {
            "monospace" -> Typeface.MONOSPACE
            "serif" -> Typeface.SERIF
            "sans" -> Typeface.SANS_SERIF
            else -> fuenteJakartaRegular
        }

        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        aplicarColoresUI()
        actualizarReloj()
        renderizarBarraFavoritas()
        actualizarListaApps(textoIngresado)
    }

    private fun aplicarColoresUI() {
        try {
            val colorBase = Color.parseColor(colorTexto)
            val colorWidgetParsed = Color.parseColor(colorWidget)
            val colorWidgetTenue = colorTenueWidget(colorWidgetParsed)
            val colorFondoDeseado = Color.parseColor(colorFondo)

            rootLayout.setBackgroundColor(Color.BLACK)

            val fondoInterior: Drawable = when (tipoFondo) {
                "imagen" -> {
                    crearDrawableFondoImagen(rutaImagenFondo, oscurecerImagen, colorFondoDeseado)
                        ?: GradientDrawable().apply {
                            shape = GradientDrawable.RECTANGLE
                            cornerRadius = dpToPxFloat(22f)
                            setColor(colorFondoDeseado)
                        }
                }
                "degradado" -> crearDrawableDegradado(coloresDegradado, colorFondoDeseado)
                else -> GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dpToPxFloat(22f)
                    setColor(colorFondoDeseado)
                }
            }
            marcoGlassPantalla.background = fondoInterior

            marcoRelojCircular.background = null

            contenedorFavoritas.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPxFloat(18f)
                setColor(Color.argb(36, 0, 0, 0))
                setStroke(
                    dpToPx(1).coerceAtLeast(1),
                    Color.argb(12, Color.red(colorBase), Color.green(colorBase), Color.blue(colorBase))
                )
            }

            contenedorRectanguloApps.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPxFloat(20f)
                setColor(Color.argb(32, 0, 0, 0))
                setStroke(
                    dpToPx(1).coerceAtLeast(1),
                    Color.argb(12, Color.red(colorBase), Color.green(colorBase), Color.blue(colorBase))
                )
            }

            barraAccionesInferior.background = null

            txtBateria.setTextColor(colorWidgetParsed)
            txtBateria.setTypeface(familiaFuente, Typeface.NORMAL)
            txtBateria.textSize = tamanoFuenteListas
            txtBateria.background = null

            txtFechaWidget.setTextColor(colorWidgetParsed)
            txtFechaWidget.setTypeface(familiaFuente, Typeface.NORMAL)
            txtFechaWidget.textSize = tamanoFuenteListas
            txtFechaWidget.background = null

            actualizarIconoOjo()

            btnBuscarLupa.setImageDrawable(crearDrawableLupa(colorWidgetTenue))
            btnBuscarLupa.background = null

            btnIconConfig.setImageDrawable(crearDrawableAjustes(colorWidgetTenue))
            btnIconConfig.background = null

            inputTerminal.setTextColor(colorBase)
            inputTerminal.setHintTextColor(
                Color.argb(120, Color.red(colorBase), Color.green(colorBase), Color.blue(colorBase))
            )
            inputTerminal.setTypeface(familiaFuente, Typeface.NORMAL)
            inputTerminal.textSize = tamanoFuenteListas

            val fondoBuscador = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPxFloat(12f)
                setColor(Color.argb(36, 0, 0, 0))
                setStroke(
                    dpToPx(1).coerceAtLeast(1),
                    Color.argb(16, Color.red(colorBase), Color.green(colorBase), Color.blue(colorBase))
                )
            }
            contenedorBuscador.background = fondoBuscador
        } catch (_: Exception) {
        }
    }

    private fun renderizarBarraFavoritas() {
        contenedorFavoritas.removeAllViews()

        val listaFavs = todasLasAppsInstaladas.keys
            .filter { appsFavoritas.contains(it) }
            .sorted()
            .take(5)

        if (listaFavs.isEmpty()) {
            contenedorFavoritas.visibility = View.GONE
            return
        }

        contenedorFavoritas.visibility = View.VISIBLE

        val colorBase = try {
            Color.parseColor(colorTexto)
        } catch (_: Exception) {
            Color.WHITE
        }

        val tamanoIconoPx = dpToPx(tamanoIconoFavoritoDp)
        val tamanoCajaFav = tamanoIconoPx + dpToPx(8)

        fun crearVistaFavorita(nombreApp: String): View {
            val icono = prepararIconoSegunEstilo(todasLasAppsInstaladas[nombreApp], colorBase, tamanoIconoPx)
            val contenedorItem = FrameLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(tamanoCajaFav, tamanoCajaFav)
                isClickable = true
                isFocusable = true
                setOnClickListener { abrirApp(nombreApp) }
                setOnLongClickListener {
                    mostrarMenuContextualApp(nombreApp)
                    true
                }
            }

            if (estiloIconos == "ocultar" || icono == null) {
                val tv = TextView(this).apply {
                    text = nombreApp
                    textSize = tamanoFuenteListas + 1f
                    setTypeface(familiaFuente, Typeface.NORMAL)
                    setTextColor(colorBase)
                    gravity = Gravity.CENTER
                    maxLines = 1
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.CENTER
                    )
                }
                contenedorItem.addView(tv)
            } else {
                val img = ImageView(this).apply {
                    setImageDrawable(icono)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    contentDescription = nombreApp
                    layoutParams = FrameLayout.LayoutParams(tamanoIconoPx, tamanoIconoPx, Gravity.CENTER)
                }
                contenedorItem.addView(img)
            }

            if (tieneNotificacionActiva(nombreApp)) {
                contenedorItem.addView(crearPuntitoNotificacion(colorBase))
            }

            return contenedorItem
        }

        for (i in listaFavs.indices) {
            contenedorFavoritas.addView(crearVistaFavorita(listaFavs[i]))
            if (i < listaFavs.lastIndex) {
                contenedorFavoritas.addView(
                    View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                    }
                )
            }
        }
    }

    private fun actualizarReloj() {
        val indice = contenedorReloj.indexOfChild(txtRelojWidget)
        if (indice >= 0) {
            contenedorReloj.removeViewAt(indice)
        }

        val colorWidgetParsed = try {
            Color.parseColor(colorWidget)
        } catch (_: Exception) {
            Color.WHITE
        }

        txtRelojWidget = if (tipoReloj == "analogico") {
            val tamanoRelojPx = dpToPx(152)
            RelojConstelacionSinSegundero(
                context = this,
                colorWidget = colorWidgetParsed
            ).apply {
                id = R.id.txtRelojWidget
                layoutParams = LinearLayout.LayoutParams(tamanoRelojPx, tamanoRelojPx).apply {
                    gravity = Gravity.CENTER
                }
            }
        } else {
            RelojDigitalConSegundosChicos(
                context = this,
                colorWidget = colorWidgetParsed,
                tipoFuente = familiaFuente
            ).apply {
                id = R.id.txtRelojWidget
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    gravity = Gravity.CENTER
                }
            }
        }

        if (indice >= 0) {
            contenedorReloj.addView(txtRelojWidget, indice)
        } else {
            contenedorReloj.addView(txtRelojWidget)
        }
    }

    private fun crearElementoAppLista(nombre: String): View {
        val colorBase = try {
            Color.parseColor(colorTexto)
        } catch (_: Exception) {
            Color.WHITE
        }
        val colorEtiqueta = try {
            Color.parseColor(colorTextoIcono)
        } catch (_: Exception) {
            colorBase
        }

        val tamanoTextoApp = tamanoFuenteListas + 2f
        val tamanoIconoPx = dpToPx(tamanoIconoVisiblesDp)
        val icono = prepararIconoSegunEstilo(todasLasAppsInstaladas[nombre], colorBase, tamanoIconoPx)

        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dpToPx(4), dpToPx(8), dpToPx(4), dpToPx(8))
            background = null
            isClickable = true
            isFocusable = true
            setOnClickListener { abrirApp(nombre) }
            setOnLongClickListener {
                mostrarMenuContextualApp(nombre)
                true
            }

            if (estiloIconos != "ocultar" && icono != null) {
                val cajaImg = FrameLayout(this@MainActivity).apply {
                    val cajaSize = tamanoIconoPx + dpToPx(6)
                    layoutParams = LinearLayout.LayoutParams(cajaSize, cajaSize).apply {
                        marginEnd = dpToPx(14)
                    }
                }
                val img = ImageView(this@MainActivity).apply {
                    setImageDrawable(icono)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    layoutParams = FrameLayout.LayoutParams(tamanoIconoPx, tamanoIconoPx, Gravity.CENTER)
                }
                cajaImg.addView(img)
                if (tieneNotificacionActiva(nombre)) {
                    cajaImg.addView(crearPuntitoNotificacion(colorBase))
                }
                addView(cajaImg)
            } else if (tieneNotificacionActiva(nombre)) {
                val puntoFila = View(this@MainActivity).apply {
                    val d = dpToPx(10)
                    layoutParams = LinearLayout.LayoutParams(d, d).apply {
                        marginEnd = dpToPx(10)
                    }
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.OVAL
                        setColor(colorBase)
                    }
                }
                addView(puntoFila)
            }

            val tv = TextView(this@MainActivity).apply {
                text = nombre
                textSize = tamanoTextoApp
                setTypeface(familiaFuente, Typeface.NORMAL)
                setTextColor(colorEtiqueta)
                background = null
            }
            addView(tv)
        }
    }

    private fun crearElementoSoloIcono(nombre: String, anchoCeldaPx: Int, mostrarNombre: Boolean): View {
        val colorBase = try {
            Color.parseColor(colorTexto)
        } catch (_: Exception) {
            Color.WHITE
        }
        val colorFondoCaja = try {
            Color.parseColor(colorFondoIcono)
        } catch (_: Exception) {
            Color.parseColor("#161B24")
        }
        val colorEtiqueta = try {
            Color.parseColor(colorTextoIcono)
        } catch (_: Exception) {
            Color.WHITE
        }

        val tamanoIconoPx = dpToPx(tamanoIconoVisiblesDp)
        val paddingCajaPx = dpToPx(8)
        val tamanoCajaPx = tamanoIconoPx + (paddingCajaPx * 2)
        val icono = prepararIconoSegunEstilo(todasLasAppsInstaladas[nombre], colorBase, tamanoIconoPx)

        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(anchoCeldaPx, LinearLayout.LayoutParams.WRAP_CONTENT)
            setPadding(dpToPx(2), dpToPx(8), dpToPx(2), dpToPx(8))
            isClickable = true
            isFocusable = true
            setOnClickListener { abrirApp(nombre) }
            setOnLongClickListener {
                mostrarMenuContextualApp(nombre)
                true
            }

            val cajaIcono = FrameLayout(this@MainActivity).apply {
                layoutParams = LinearLayout.LayoutParams(tamanoCajaPx, tamanoCajaPx).apply {
                    gravity = Gravity.CENTER_HORIZONTAL
                    bottomMargin = if (mostrarNombre) dpToPx(5) else 0
                }
                if (usarFondoIcono) {
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = dpToPxFloat(radioFondoIconoDp.toFloat())
                        setColor(colorFondoCaja)
                    }
                } else {
                    background = null
                }
            }

            if (estiloIconos != "ocultar" && icono != null) {
                val img = ImageView(this@MainActivity).apply {
                    setImageDrawable(icono)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    layoutParams = FrameLayout.LayoutParams(tamanoIconoPx, tamanoIconoPx, Gravity.CENTER)
                }
                cajaIcono.addView(img)
            } else {
                val inicial = TextView(this@MainActivity).apply {
                    text = nombre.take(1).uppercase()
                    textSize = tamanoFuenteListas + 2f
                    setTypeface(familiaFuente, Typeface.NORMAL)
                    setTextColor(colorEtiqueta)
                    gravity = Gravity.CENTER
                    layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        Gravity.CENTER
                    )
                }
                cajaIcono.addView(inicial)
            }

            if (tieneNotificacionActiva(nombre)) {
                cajaIcono.addView(crearPuntitoNotificacion(colorBase))
            }

            addView(cajaIcono)

            if (mostrarNombre) {
                val tv = TextView(this@MainActivity).apply {
                    text = nombre
                    textSize = (tamanoFuenteListas - 2f).coerceAtLeast(10f)
                    setTypeface(familiaFuente, Typeface.NORMAL)
                    setTextColor(colorEtiqueta)
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                }
                addView(tv)
            }
        }
    }

    private fun renderizarCuadriculaSoloIconos(apps: List<String>, mostrarNombre: Boolean) {
        val cols = columnasCuadricula.coerceIn(2, 6)
        val anchoDisponiblePx = (resources.displayMetrics.widthPixels - dpToPx(64)).coerceAtLeast(dpToPx(180))
        val anchoCeldaPx = (anchoDisponiblePx / cols).coerceAtLeast(dpToPx(52))

        var indice = 0
        while (indice < apps.size) {
            val fin = min(indice + cols, apps.size)
            val filaApps = apps.subList(indice, fin)
            val esFilaCompleta = filaApps.size == cols

            val filaLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            if (esFilaCompleta) {
                for (i in filaApps.indices) {
                    filaLayout.addView(crearElementoSoloIcono(filaApps[i], anchoCeldaPx, mostrarNombre))
                    if (i < filaApps.lastIndex) {
                        filaLayout.addView(
                            View(this).apply {
                                layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                            }
                        )
                    }
                }
            } else {
                filaLayout.addView(
                    View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                    }
                )
                for (i in filaApps.indices) {
                    filaLayout.addView(crearElementoSoloIcono(filaApps[i], anchoCeldaPx, mostrarNombre))
                    if (i < filaApps.lastIndex) {
                        filaLayout.addView(
                            View(this).apply {
                                layoutParams = LinearLayout.LayoutParams(dpToPx(8), 1)
                            }
                        )
                    }
                }
                filaLayout.addView(
                    View(this).apply {
                        layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                    }
                )
            }

            layoutListaApps.addView(filaLayout)
            indice = fin
        }
    }

    private fun configurarBuscador() {
        inputTerminal.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                textoIngresado = s.toString()
                actualizarListaApps(textoIngresado)
            }
        })
    }

    private fun actualizarListaApps(filtro: String) {
        layoutListaApps.removeAllViews()

        val verTodasAhora = mostrarTodasManual || (buscarEnTodas && filtro.isNotBlank())
        val listaBase = if (verTodasAhora) todasLasAppsInstaladas.keys else appsPantalla
        val filtradas = listaBase.filter { it.contains(filtro, ignoreCase = true) }.sorted()

        if (listaBase.isEmpty() && !verTodasAhora && appsFavoritas.isEmpty()) {
            val msg = TextView(this).apply {
                text = getString(R.string.msg_config_apps)
                setTextColor(Color.parseColor("#888888"))
                textSize = tamanoFuenteListas
                setTypeface(familiaFuente, Typeface.NORMAL)
                setPadding(0, 16, 0, 16)
            }
            layoutListaApps.addView(msg)
            return
        }

        if (filtradas.isEmpty()) {
            val msg = TextView(this).apply {
                text = getString(R.string.msg_sin_coincidencia)
                setTextColor(Color.parseColor("#888888"))
                textSize = tamanoFuenteListas
                setTypeface(familiaFuente, Typeface.NORMAL)
                setPadding(0, 16, 0, 16)
            }
            layoutListaApps.addView(msg)
            return
        }

        when (modoVistaApps) {
            "solo_iconos" -> renderizarCuadriculaSoloIconos(filtradas, mostrarNombre = true)
            "solo_iconos_sin_texto" -> renderizarCuadriculaSoloIconos(filtradas, mostrarNombre = false)
            else -> {
                for (app in filtradas) {
                    val item = crearElementoAppLista(app)
                    item.layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    layoutListaApps.addView(item)
                }
            }
        }
    }

    private fun iniciarFechaEnVivo() {
        runnableFecha = object : Runnable {
            override fun run() {
                val ahora = Date()
                val prefs = getSharedPreferences("ShellScreenPrefs", Context.MODE_PRIVATE)
                val idiomaActual = prefs.getString("appIdioma", "sistema") ?: "sistema"

                val localeActual = if (idiomaActual == "sistema") {
                    Locale.getDefault()
                } else {
                    Locale(idiomaActual)
                }

                val formatoFecha = SimpleDateFormat("EEEE d", localeActual)
                txtFechaWidget.text = formatoFecha.format(ahora).replaceFirstChar { it.uppercase() }

                handler.postDelayed(this, 60000)
            }
        }
        handler.post(runnableFecha)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnableFecha)
    }

    companion object {
        const val ACTION_NOTIFICACIONES_ACTUALIZADAS = "com.ilmer.shellscreen.NOTIFICACIONES_ACTUALIZADAS"
        const val EXTRA_PAQUETES_ACTIVOS = "paquetes_activos"
    }

    private class RelojDigitalConSegundosChicos(
        context: Context,
        colorWidget: Int,
        tipoFuente: Typeface
    ) : LinearLayout(context) {

        private val txtHoraMinuto = TextView(context).apply {
            text = "00:00"
            textSize = 60f
            setTypeface(tipoFuente, Typeface.NORMAL)
            setTextColor(colorWidget)
        }

        private val txtSegundos = TextView(context).apply {
            text = "00"
            textSize = 18f
            setTypeface(tipoFuente, Typeface.NORMAL)
            setTextColor(
                Color.argb(
                    165,
                    Color.red(colorWidget),
                    Color.green(colorWidget),
                    Color.blue(colorWidget)
                )
            )
            val padStart = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                5f,
                resources.displayMetrics
            ).toInt()
            setPadding(padStart, 0, 0, 0)
        }

        private val ticker = object : Runnable {
            override fun run() {
                if (isShown && isAttachedToWindow) {
                    val cal = Calendar.getInstance()
                    val hh = String.format(Locale.getDefault(), "%02d", cal.get(Calendar.HOUR_OF_DAY))
                    val mm = String.format(Locale.getDefault(), "%02d", cal.get(Calendar.MINUTE))
                    val ss = String.format(Locale.getDefault(), "%02d", cal.get(Calendar.SECOND))

                    txtHoraMinuto.text = "$hh:$mm"
                    txtSegundos.text = ss
                    postDelayed(this, 1000L)
                }
            }
        }

        init {
            orientation = HORIZONTAL
            gravity = Gravity.BOTTOM
            addView(txtHoraMinuto)
            addView(txtSegundos)
        }

        override fun onVisibilityChanged(changedView: View, visibility: Int) {
            super.onVisibilityChanged(changedView, visibility)
            removeCallbacks(ticker)
            if (visibility == VISIBLE && isAttachedToWindow) {
                post(ticker)
            }
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            removeCallbacks(ticker)
            post(ticker)
        }

        override fun onDetachedFromWindow() {
            removeCallbacks(ticker)
            super.onDetachedFromWindow()
        }
    }

    private class RelojConstelacionSinSegundero(
        context: Context,
        colorWidget: Int
    ) : View(context) {

        private val paintPrincipal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(
                115,
                Color.red(colorWidget),
                Color.green(colorWidget),
                Color.blue(colorWidget)
            )
        }

        private val paintSecundario = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = Color.argb(
                75,
                Color.red(colorWidget),
                Color.green(colorWidget),
                Color.blue(colorWidget)
            )
        }

        private val paintHora = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorWidget
            style = Paint.Style.STROKE
            strokeWidth = 6.5f
            strokeCap = Paint.Cap.ROUND
        }

        private val paintMinuto = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorWidget
            style = Paint.Style.STROKE
            strokeWidth = 4.2f
            strokeCap = Paint.Cap.ROUND
        }

        private val paintCentro = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = colorWidget
            style = Paint.Style.FILL
        }

        private val ticker = object : Runnable {
            override fun run() {
                if (isShown && isAttachedToWindow) {
                    invalidate()
                    postDelayed(this, 1000L)
                }
            }
        }

        override fun onVisibilityChanged(changedView: View, visibility: Int) {
            super.onVisibilityChanged(changedView, visibility)
            removeCallbacks(ticker)
            if (visibility == VISIBLE && isAttachedToWindow) {
                post(ticker)
            }
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            removeCallbacks(ticker)
            post(ticker)
        }

        override fun onDetachedFromWindow() {
            removeCallbacks(ticker)
            super.onDetachedFromWindow()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val radioPuntos = min(cx, cy) - dp(8f)

            val cal = Calendar.getInstance()
            val horas = cal.get(Calendar.HOUR)
            val minutos = cal.get(Calendar.MINUTE)
            val segundos = cal.get(Calendar.SECOND)

            val indiceOculto = if (segundos % 5 == 0) (segundos / 5) else -1

            for (i in 0 until 12) {
                if (i == indiceOculto) continue

                val angulo = Math.toRadians((i * 30.0) - 90.0)
                val px = (cx + cos(angulo) * radioPuntos).toFloat()
                val py = (cy + sin(angulo) * radioPuntos).toFloat()
                val esCardinal = i % 3 == 0

                if (esCardinal) {
                    canvas.drawCircle(px, py, dp(2.7f), paintPrincipal)
                } else {
                    canvas.drawCircle(px, py, dp(1.8f), paintSecundario)
                }
            }

            val minutoSuave = minutos + segundos / 60.0
            val horaSuave = horas + minutoSuave / 60.0

            val anguloHora = Math.toRadians((horaSuave * 30.0) - 90.0)
            val anguloMinuto = Math.toRadians((minutoSuave * 6.0) - 90.0)

            canvas.drawLine(
                cx,
                cy,
                (cx + cos(anguloHora) * radioPuntos * 0.50).toFloat(),
                (cy + sin(anguloHora) * radioPuntos * 0.50).toFloat(),
                paintHora
            )

            canvas.drawLine(
                cx,
                cy,
                (cx + cos(anguloMinuto) * radioPuntos * 0.74).toFloat(),
                (cy + sin(anguloMinuto) * radioPuntos * 0.74).toFloat(),
                paintMinuto
            )

            canvas.drawCircle(cx, cy, dp(4f), paintCentro)
        }

        private fun dp(valor: Float): Float {
            return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                valor,
                resources.displayMetrics
            )
        }
    }
}