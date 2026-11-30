package com.mediax.player;
import static org.junit.Assert.*;
import com.mediax.player.data.Result;
import org.junit.Test;
public class ResultTest {
    @Test public void successState() { Result<String> r = Result.success("ok"); assertTrue(r.isSuccess()); assertEquals("ok", r.getData()); }
    @Test public void errorState() { Result<String> r = Result.error("err", null); assertTrue(r.isError()); assertEquals("err", r.getErrorMessage()); }
}
