package net.sf.hannah.appnana.users;

public sealed interface UserPayload permits UserRequest, UserUpdateRequest {

    default String getPayloadType() {
        return this.getClass().getSimpleName();
    }
}
