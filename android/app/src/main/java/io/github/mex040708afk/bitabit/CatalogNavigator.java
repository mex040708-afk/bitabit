package io.github.mex040708afk.bitabit;

/** Cómo se mueven las pantallas del catálogo entre sí; la implementa {@link HomeFragment}. */
interface CatalogNavigator {

    void openArtist(long artistId, String title);

    void openAlbum(long albumId, String title);
}
