package rush.hour.service.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import rush.hour.model.GameState;
import rush.hour.model.InputType;
import rush.hour.service.ui.printer.ConsolePrinter;
import rush.hour.service.ui.reader.ConsoleReader;

@ExtendWith(MockitoExtension.class)
class InputValidatorTest {
    @Mock
    private ConsoleReader reader;

    @Mock
    private ConsolePrinter printer;

    private InputValidator underTest;

    @BeforeEach
    void setUp() {
        underTest = new InputValidator(reader, printer);
    }

    @Test
    void testGetValidMoveInputRetriesOnInvalidFormat() {
        when(reader.readLine()).thenReturn("rossz_input", "E3 E4");

        String result = underTest.getValidInput(GameState.STATE_IN_GAME, InputType.IN_GAME_CHOICE);

        assertEquals("e3 e4", result);
    }
}