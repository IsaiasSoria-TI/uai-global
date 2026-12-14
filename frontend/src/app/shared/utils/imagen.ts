const LADO_MAXIMO = 1280;

/**
 * Reduce una foto a JPEG en el navegador: cabe cualquier original y no viajan sus metadatos
 * (por ejemplo, la ubicación). Falla si el archivo no es una imagen.
 */
export async function reducirImagen(archivo: File): Promise<{ jpeg: Blob; vista: string }> {
  const foto = await createImageBitmap(archivo);
  const escala = Math.min(1, LADO_MAXIMO / Math.max(foto.width, foto.height));
  const lienzo = document.createElement('canvas');
  lienzo.width = Math.max(1, Math.round(foto.width * escala));
  lienzo.height = Math.max(1, Math.round(foto.height * escala));
  const pincel = lienzo.getContext('2d')!;
  // JPEG no tiene transparencia: sin este fondo, un PNG transparente saldría negro.
  pincel.fillStyle = '#ffffff';
  pincel.fillRect(0, 0, lienzo.width, lienzo.height);
  pincel.drawImage(foto, 0, 0, lienzo.width, lienzo.height);
  foto.close();

  const vista = lienzo.toDataURL('image/jpeg', 0.85);
  const jpeg = await new Promise<Blob | null>((listo) => lienzo.toBlob(listo, 'image/jpeg', 0.85));
  if (!jpeg) {
    throw new Error('No se pudo convertir la imagen');
  }
  return { jpeg, vista };
}
