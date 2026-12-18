package pe.brasaschicken.entidades;

import java.io.Serializable;
import javax.persistence.*;

@Entity
@Table(name = "serie_comprobante")
public class SerieComprobante implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "idSerie")
    private Integer idSerie;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipoComprobante")
    private TipoComprobante tipoComprobante;

    @Column(name = "serie", length = 4)
    private String serie;

    @Column(name = "ultimoNumero")
    private Integer ultimoNumero;

    public SerieComprobante() {}

    public Integer getIdSerie() { return idSerie; }
    public void setIdSerie(Integer v) { idSerie = v; }
    public TipoComprobante getTipoComprobante() { return tipoComprobante; }
    public void setTipoComprobante(TipoComprobante v) { tipoComprobante = v; }
    public String getSerie() { return serie; }
    public void setSerie(String v) { serie = v; }
    public Integer getUltimoNumero() { return ultimoNumero; }
    public void setUltimoNumero(Integer v) { ultimoNumero = v; }
}
