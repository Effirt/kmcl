package cd.cc.effirt.kinastminecraftlauncher.auth;

import com.google.gson.JsonObject;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

public record AccountRecord(String name, UUID uuid, AccountTypeEnum type, JsonObject msaTokens) {

    public AccountRecord {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("name is blank");
        if (uuid == null) throw new IllegalArgumentException("uuid is null");
        if (type == null) throw new IllegalArgumentException("type is null");
        if (type == AccountTypeEnum.MSA && msaTokens == null)
            throw new IllegalArgumentException("MSA account requires tokens");
    }

    public static AccountRecord offline(String name) {
        UUID uuid = UUID.nameUUIDFromBytes(
                ("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
        return new AccountRecord(name, uuid, AccountTypeEnum.OFFLINE, null);
    }

    public static AccountRecord msa(String name, UUID uuid, JsonObject tokens) {
        return new AccountRecord(name, uuid, AccountTypeEnum.MSA, tokens);
    }

    @Override
    public String toString() {
        return "Name=" + name + " (UUID: " + uuid + ", type: " + type + ")";
    }
}