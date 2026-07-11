package nl.wachtwoordmanager;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;

import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Beheert een AES-sleutel in de Android Keystore die alleen bruikbaar is na een
 * geslaagde biometrische controle. Het hoofdwachtwoord wordt hiermee versleuteld
 * voordat het op schijf komt, zodat er nergens een leesbare kopie van het
 * wachtwoord blijft staan (ook niet voor iemand met root-toegang tot de prefs).
 */
public class BiometrieSleutel {
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String ALIAS = "wachtwoordmanager_bio_sleutel";
    private static final String ALGORITME = "AES/GCM/NoPadding";
    private static final int GCM_TAG_BITS = 128;

    /** Maakt de sleutel aan (of vervangt hem) in de Keystore, gebonden aan biometrie. */
    public static void maakSleutelAan() throws Exception {
        KeyGenerator generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
        KeyGenParameterSpec spec = new KeyGenParameterSpec.Builder(ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setUserAuthenticationRequired(true)
                .setInvalidatedByBiometricEnrollment(true)
                .build();
        generator.init(spec);
        generator.generateKey();
    }

    public static boolean sleutelBestaat() throws Exception {
        KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
        ks.load(null);
        return ks.containsAlias(ALIAS);
    }

    public static void verwijderSleutel() throws Exception {
        KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
        ks.load(null);
        if (ks.containsAlias(ALIAS)) ks.deleteEntry(ALIAS);
    }

    private static SecretKey getSleutel() throws Exception {
        KeyStore ks = KeyStore.getInstance(KEYSTORE_PROVIDER);
        ks.load(null);
        return (SecretKey) ks.getKey(ALIAS, null);
    }

    /** Cipher voor het versleutelen van het hoofdwachtwoord; moet via BiometricPrompt geautoriseerd worden. */
    public static Cipher cipherVoorVersleutelen() throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITME);
        cipher.init(Cipher.ENCRYPT_MODE, getSleutel());
        return cipher;
    }

    /** Cipher voor het ontsleutelen; de IV komt uit de eerder opgeslagen token. */
    public static Cipher cipherVoorOntsleutelen(byte[] iv) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITME);
        cipher.init(Cipher.DECRYPT_MODE, getSleutel(), new GCMParameterSpec(GCM_TAG_BITS, iv));
        return cipher;
    }
}
