package com.mediax.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.mediax.player.data.Result;

import org.junit.Test;

public class ResultTest {

    @Test
    public void successState_exposesDataAndStatus() {
        Result<String> result = Result.success("ready");
        assertTrue(result.isSuccess());
        assertFalse(result.isLoading());
        assertFalse(result.isError());
        assertEquals("ready", result.getData());
        assertNull(result.getErrorMessage());
    }

    @Test
    public void errorState_exposesMessage() {
        Result<String> result = Result.error("IO failure", null);
        assertTrue(result.isError());
        assertEquals("IO failure", result.getErrorMessage());
        assertNull(result.getData());
    }
}
