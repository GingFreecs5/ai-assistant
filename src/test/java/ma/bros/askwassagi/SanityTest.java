package ma.bros.askwassagi;


import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SanityTest {

    @Test
    void sanity() {
        assertThat(1 + 1).isEqualTo(2);
    }
}
