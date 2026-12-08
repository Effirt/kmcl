package cd.cc.effirt.kinastminecraftlauncher.auth;

import cd.cc.effirt.kinastminecraftlauncher.KmclLogHelper;
import cd.cc.effirt.kinastminecraftlauncher.VersionProvider;
import com.google.gson.JsonObject;
import net.lenni0451.commons.httpclient.HttpClient;
import net.raphimc.minecraftauth.MinecraftAuth;
import net.raphimc.minecraftauth.java.JavaAuthManager;
import net.raphimc.minecraftauth.java.model.MinecraftProfile;
import net.raphimc.minecraftauth.msa.model.MsaDeviceCode;
import net.raphimc.minecraftauth.msa.service.impl.DeviceCodeMsaAuthService;

import java.io.IOException;
import java.util.UUID;
import java.util.function.Consumer;

public class MicrosoftAuthManager {

    private static final String S = "KinastMinecraftLauncher/" + VersionProvider.getVer();

    public static AccountRecord login() throws IOException {
        HttpClient hc = MinecraftAuth.createHttpClient(S);
        try {
            JavaAuthManager jam = JavaAuthManager.create(hc)
                    .login(
                            (hc1, mac, cmdc) -> new DeviceCodeMsaAuthService(hc1, mac, cmdc, 15 * 60_000),
                            (Consumer<MsaDeviceCode>) cmdc -> KmclLogHelper.info(cmdc.getDirectVerificationUri())
                    );

            MinecraftProfile mp = jam.getMinecraftProfile().getUpToDate();
            String s = mp.getName();
            UUID uuid = mp.getId();
            JsonObject jo = JavaAuthManager.toJson(jam);
            return AccountRecord.msa(s, uuid, jo);
        } catch (Exception e) {
            throw new IOException("Microsoft login failed", e);
        }
    }
}