package net.theniceway.launcher

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.net.InetSocketAddress
import java.net.Socket

data class SavedServer(val name: String, val host: String, val port: Int = 25565)

data class ServerPing(val online: Boolean, val description: String = "", val players: String = "", val latencyMs: Long? = null, val error: String? = null)

object ServerRepository {
    private const val PREFS = "niceway_servers"
    private const val KEY = "items"

    fun load(context: Context): List<SavedServer> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val array = JSONArray(raw)
        return (0 until array.length()).mapNotNull { i ->
            val o = array.optJSONObject(i) ?: return@mapNotNull null
            val host = o.optString("host").trim()
            val port = o.optInt("port", 25565)
            if (host.isBlank() || port !in 1..65535) null
            else SavedServer(o.optString("name").ifBlank { host }, host, port)
        }
    }

    fun save(context: Context, servers: List<SavedServer>) {
        val array = JSONArray()
        servers.forEach { server ->
            array.put(JSONObject().put("name", server.name).put("host", server.host).put("port", server.port))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
    }

    fun ping(server: SavedServer): ServerPing {
        val started = System.currentTimeMillis()
        return try {
            Socket().use { socket ->
                socket.tcpNoDelay = true
                socket.connect(InetSocketAddress(server.host, server.port), 4500)
                socket.soTimeout = 4500
                val output = DataOutputStream(socket.getOutputStream())
                val input = DataInputStream(socket.getInputStream())

                val handshake = ByteArrayOutputStream()
                writeVarInt(handshake, 767)
                val hostBytes = server.host.toByteArray(Charsets.UTF_8)
                writeVarInt(handshake, hostBytes.size)
                handshake.write(hostBytes)
                handshake.write((server.port shr 8) and 0xFF)
                handshake.write(server.port and 0xFF)
                writeVarInt(handshake, 1)
                val packet = ByteArrayOutputStream()
                writeVarInt(packet, 0)
                packet.write(handshake.toByteArray())
                writeVarInt(output, packet.size())
                output.write(packet.toByteArray())
                output.flush()

                val request = ByteArrayOutputStream()
                writeVarInt(request, 0)
                writeVarInt(output, request.size())
                output.write(request.toByteArray())
                output.flush()

                readVarInt(input)
                val packetId = readVarInt(input)
                if (packetId != 0) error("Неожиданный ответ сервера.")
                val length = readVarInt(input)
                if (length !in 1..1_000_000) error("Некорректный ответ сервера.")
                val bytes = ByteArray(length)
                input.readFully(bytes)
                val json = JSONObject(String(bytes, Charsets.UTF_8))
                val players = json.optJSONObject("players")
                val sample = if (players != null) "${players.optInt("online")}/${players.optInt("max")}" else ""
                val description = json.opt("description")?.let { value ->
                    if (value is JSONObject) value.optString("text") else value.toString()
                }.orEmpty().ifBlank { "Сервер отвечает" }
                ServerPing(true, description.take(120), sample, System.currentTimeMillis() - started)
            }
        } catch (e: Exception) {
            ServerPing(false, error = e.message?.take(100) ?: "Нет ответа")
        }
    }

    private fun writeVarInt(out: ByteArrayOutputStream, value: Int) {
        var v = value
        while (true) {
            if ((v and -128) == 0) { out.write(v); return }
            out.write((v and 127) or 128)
            v = v ushr 7
        }
    }

    private fun writeVarInt(out: DataOutputStream, value: Int) {
        var v = value
        while (true) {
            if ((v and -128) == 0) { out.writeByte(v); return }
            out.writeByte((v and 127) or 128)
            v = v ushr 7
        }
    }

    private fun readVarInt(input: DataInputStream): Int {
        var result = 0
        var count = 0
        while (true) {
            val read = input.readUnsignedByte()
            result = result or ((read and 127) shl (7 * count))
            count++
            if (count > 5) error("Слишком длинный VarInt.")
            if ((read and 128) == 0) return result
        }
    }
}
