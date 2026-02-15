package com.example.deberbimestral;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pedidos")
public class Pedido implements Parcelable {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String nombreCliente;
    public String telefono;
    public String direccion;
    public String detalle;
    public String tipoPago;
    public String fotoPath;
    public double latitud;
    public double longitud;
    public long fechaCreacion;
    public String estado;

    public Pedido() {}

    public Pedido(String nombreCliente, String telefono, String direccion, String detalle,
                  String tipoPago, String fotoPath, double latitud, double longitud,
                  long fechaCreacion, String estado) {
        this.nombreCliente = nombreCliente;
        this.telefono = telefono;
        this.direccion = direccion;
        this.detalle = detalle;
        this.tipoPago = tipoPago;
        this.fotoPath = fotoPath;
        this.latitud = latitud;
        this.longitud = longitud;
        this.fechaCreacion = fechaCreacion;
        this.estado = estado;
    }

    // --- Implementación de Parcelable ---

    protected Pedido(Parcel in) {
        id = in.readInt();
        nombreCliente = in.readString();
        telefono = in.readString();
        direccion = in.readString();
        detalle = in.readString();
        tipoPago = in.readString();
        fotoPath = in.readString();
        latitud = in.readDouble();
        longitud = in.readDouble();
        fechaCreacion = in.readLong();
        estado = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(nombreCliente);
        dest.writeString(telefono);
        dest.writeString(direccion);
        dest.writeString(detalle);
        dest.writeString(tipoPago);
        dest.writeString(fotoPath);
        dest.writeDouble(latitud);
        dest.writeDouble(longitud);
        dest.writeLong(fechaCreacion);
        dest.writeString(estado);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Pedido> CREATOR = new Creator<Pedido>() {
        @Override
        public Pedido createFromParcel(Parcel in) {
            return new Pedido(in);
        }

        @Override
        public Pedido[] newArray(int size) {
            return new Pedido[size];
        }
    };
}
