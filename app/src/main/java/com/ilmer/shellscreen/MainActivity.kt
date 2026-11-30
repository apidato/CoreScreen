package com.ilmer.shellscreen

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.ValueAnimator
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.os.BatteryManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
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
    private lateinit var btnToggleTodasApps: ImageView
    private lateinit var btnIconConfig: ImageView
    private lateinit var btnBuscarLupa: ImageView
    private lateinit var txtBateria: TextView
    private lateinit var contenedorReloj: LinearLayout
    private lateinit var txtRelojWidget: View
    private lateinit var separadorReloj: View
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
    private var tipoFondo = "solido"
    private var rutaImagenFondo = ""
    private var oscurecerImagen = 45
    private var coloresDegradado = "#000000, #111827"
    private var tipoReloj = "digital"
    private var buscarEnTodas = false
    private var appsFavoritas = setOf<String>()
    private var appsPantalla = setOf<String>()
    private var todasLasAppsInstaladas = mapOf<String, Pair<String, Drawable>>()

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
        btnToggleTodasApps = findViewById(R.id.btnToggleTodasApps)
        btnIconConfig = findViewById(R.id.btnIconConfig)
        btnBuscarLupa = findViewById(R.id.btnBuscarLupa)
        txtBateria = findViewById(R.id.txtBateria)
        contenedorReloj = findViewById(R.id.contenedorReloj)
        txtRelojWidget = findViewById(R.id.txtRelojWidget)
        separadorReloj = findViewById(R.id.separadorReloj)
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
        cerrarBuscadorAcordeon(animado = false)
        cargarAppsInstaladas()
        cargarConfiguraciones()
    }

    override fun onPause() {
        super.onPause()
        try {
            unregisterReceiver(batteryReceiver)
        } catch (_: Exception) {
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

    private fun colorTenueWidget(colorWidgetBase: Int): Int {
        return Color.argb(
            150,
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

    private fun crearDrawableHendidura3D(colorLuz: Int): Drawable {
        val alturaPx = dpToPx(3).coerceAtLeast(3)
        val bmp = Bitmap.createBitmap(16, alturaPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val sombraSuperior = Paint().apply {
            color = Color.argb(175, 0, 0, 0)
            style = Paint.Style.FILL
        }
        val centroSurco = Paint().apply {
            color = Color.argb(38, 0, 0, 0)
            style = Paint.Style.FILL
        }
        val luzBiselInferior = Paint().apply {
            color = Color.argb(
                52,
                Color.red(colorLuz),
                Color.green(colorLuz),
                Color.blue(colorLuz)
            )
            style = Paint.Style.FILL
        }

        val tercio = alturaPx / 3f
        canvas.drawRect(0f, 0f, 16f, tercio, sombraSuperior)
        canvas.drawRect(0f, tercio, 16f, tercio * 2f, centroSurco)
        canvas.drawRect(0f, tercio * 2f, 16f, alturaPx.toFloat(), luzBiselInferior)

        return BitmapDrawable(resources, bmp).apply {
            tileModeX = Shader.TileMode.REPEAT
            tileModeY = Shader.TileMode.CLAMP
        }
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

        val mapaTemporal = mutableMapOf<String, Pair<String, Drawable>>()
        for (info in resolveInfos) {
            val nombre = info.loadLabel(pm).toString()
            val paquete = info.activityInfo.packageName
            val rawIcon = info.loadIcon(pm)

            val iconoLimpio = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && rawIcon is AdaptiveIconDrawable) {
                rawIcon.foreground ?: rawIcon
            } else {
                rawIcon
            }

            mapaTemporal[nombre] = Pair(paquete, iconoLimpio)
        }
        todasLasAppsInstaladas = mapaTemporal.toSortedMap(String.CASE_INSENSITIVE_ORDER)
    }

    private fun crearIconoMinimalistaSinFondo(
        source: Drawable?,
        colorDestino: Int,
        suavizadoFavorita: Boolean = false
    ): Drawable? {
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
        for (p in pixels) {
            if (Color.alpha(p) > 200) opacos++
        }

        val esBloqueSolido = opacos > totalPixeles * 0.65f
        if (esBloqueSolido) {
            val colorFondoBloque = bmp.getPixel(size / 2, 4)
            val rBg = Color.red(colorFondoBloque)
            val gBg = Color.green(colorFondoBloque)
            val bBg = Color.blue(colorFondoBloque)
            val tolerancia = 42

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
            bmp.setPixels(pixels, 0, size, 0, 0, size, size)
        }

        val factorIntensidad = if (suavizadoFavorita) 0.68f else 0.86f
        val rTarget = (Color.red(colorDestino) / 255f) * factorIntensidad
        val gTarget = (Color.green(colorDestino) / 255f) * factorIntensidad
        val bTarget = (Color.blue(colorDestino) / 255f) * factorIntensidad

        val grayscale = ColorMatrix().apply { setSaturation(0f) }

        val escala = if (suavizadoFavorita) 0.58f else 0.69f
        val offset = if (suavizadoFavorita) 42f else 35f
        val alphaFactor = if (suavizadoFavorita) 0.78f else 1f
        val tonoBalanceado = ColorMatrix(
            floatArrayOf(
                escala, 0f, 0f, 0f, offset,
                0f, escala, 0f, 0f, offset,
                0f, 0f, escala, 0f, offset,
                0f, 0f, 0f, alphaFactor, 0f
            )
        )

        val tintMatrix = ColorMatrix(
            floatArrayOf(
                rTarget, 0f, 0f, 0f, 0f,
                0f, gTarget, 0f, 0f, 0f,
                0f, 0f, bTarget, 0f, 0f,
                0f, 0f, 0f, 1f, 0f
            )
        )

        val finalMatrix = ColorMatrix().apply {
            postConcat(grayscale)
            postConcat(tonoBalanceado)
            postConcat(tintMatrix)
        }

        val resultado = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val resCanvas = Canvas(resultado)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(finalMatrix)
        }
        resCanvas.drawBitmap(bmp, 0f, 0f, paint)
        bmp.recycle()

        return BitmapDrawable(resources, resultado)
    }

    private fun abrirApp(nombreApp: String) {
        val paquete = todasLasAppsInstaladas[nombreApp]?.first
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
            val colorBordeTenue = Color.argb(80, Color.red(colorBase), Color.green(colorBase), Color.blue(colorBase))

            when (tipoFondo) {
                "imagen" -> {
                    val fondoImg = crearDrawableFondoImagen(rutaImagenFondo, oscurecerImagen, colorFondoDeseado)
                    if (fondoImg != null) {
                        rootLayout.background = fondoImg
                    } else {
                        rootLayout.setBackgroundColor(colorFondoDeseado)
                    }
                }
                "degradado" -> {
                    rootLayout.background = crearDrawableDegradado(coloresDegradado, colorFondoDeseado)
                }
                else -> {
                    rootLayout.setBackgroundColor(colorFondoDeseado)
                }
            }

            separadorReloj.background = crearDrawableHendidura3D(colorWidgetParsed)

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
            inputTerminal.setTypeface(familiaFuente, Typeface.NORMAL)
            inputTerminal.textSize = tamanoFuenteListas

            val drawableBuscador = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f
                setColor(colorFondoDeseado)
                setStroke(2, colorBordeTenue)
            }
            contenedorBuscador.background = drawableBuscador
        } catch (_: Exception) {
        }
    }

    private fun renderizarBarraFavoritas() {
        contenedorFavoritas.removeAllViews()

        val listaFavs = todasLasAppsInstaladas.keys
            .filter { appsFavoritas.contains(it) }
            .sorted()
            .take(3)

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

        val tamanoIconoPx = dpToPx(84)

        fun crearVistaIconoFavorita(nombreApp: String): ImageView {
            val icono = crearIconoMinimalistaSinFondo(
                source = todasLasAppsInstaladas[nombreApp]?.second,
                colorDestino = colorBase,
                suavizadoFavorita = false
            )
            return ImageView(this).apply {
                setImageDrawable(icono)
                scaleType = ImageView.ScaleType.FIT_CENTER
                contentDescription = nombreApp
                isClickable = true
                isFocusable = true
                layoutParams = LinearLayout.LayoutParams(tamanoIconoPx, tamanoIconoPx)
                setOnClickListener { abrirApp(nombreApp) }
            }
        }

        fun agregarEspaciadorFlexible() {
            contenedorFavoritas.addView(
                View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                }
            )
        }

        agregarEspaciadorFlexible()
        for (i in listaFavs.indices) {
            contenedorFavoritas.addView(crearVistaIconoFavorita(listaFavs[i]))
            agregarEspaciadorFlexible()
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
            val tamanoRelojPx = dpToPx(156)
            RelojConstelacionSinSegundero(
                context = this,
                colorWidget = colorWidgetParsed
            ).apply {
                id = R.id.txtRelojWidget
                layoutParams = LinearLayout.LayoutParams(tamanoRelojPx, tamanoRelojPx).apply {
                    gravity = Gravity.CENTER
                    topMargin = dpToPx(6)
                    bottomMargin = dpToPx(6)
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
                    topMargin = dpToPx(6)
                    bottomMargin = dpToPx(6)
                }
            }
        }

        if (indice >= 0) {
            contenedorReloj.addView(txtRelojWidget, indice)
        } else {
            contenedorReloj.addView(txtRelojWidget)
        }
    }

    private fun crearElementoApp(nombre: String): View {
        val colorBase = try {
            Color.parseColor(colorTexto)
        } catch (_: Exception) {
            Color.WHITE
        }

        val tamanoTextoApp = tamanoFuenteListas + 2f
        val icono = crearIconoMinimalistaSinFondo(todasLasAppsInstaladas[nombre]?.second, colorBase)
        val tamanoIconoDp = (tamanoTextoApp * 2.25f).toInt().coerceAtLeast(32)
        val tamanoIconoPx = dpToPx(tamanoIconoDp)

        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dpToPx(4), dpToPx(8), dpToPx(4), dpToPx(8))
            background = null
            isClickable = true
            isFocusable = true
            setOnClickListener { abrirApp(nombre) }

            if (icono != null) {
                val img = ImageView(this@MainActivity).apply {
                    setImageDrawable(icono)
                    scaleType = ImageView.ScaleType.FIT_CENTER
                    layoutParams = LinearLayout.LayoutParams(tamanoIconoPx, tamanoIconoPx).apply {
                        marginEnd = dpToPx(18)
                    }
                }
                addView(img)
            }

            val tv = TextView(this@MainActivity).apply {
                text = nombre
                textSize = tamanoTextoApp
                setTypeface(familiaFuente, Typeface.NORMAL)
                setTextColor(colorBase)
                background = null
            }
            addView(tv)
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

        for (app in filtradas) {
            val item = crearElementoApp(app)
            item.layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            layoutListaApps.addView(item)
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

    private class RelojDigitalConSegundosChicos(
        context: Context,
        colorWidget: Int,
        tipoFuente: Typeface
    ) : LinearLayout(context) {

        private val txtHoraMinuto = TextView(context).apply {
            text = "00:00"
            textSize = 64f
            setTypeface(tipoFuente, Typeface.NORMAL)
            setTextColor(colorWidget)
        }

        private val txtSegundos = TextView(context).apply {
            text = "00"
            textSize = 20f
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
                6f,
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