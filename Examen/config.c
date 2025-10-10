// Initial configuration
#define DEBUG 1
#define API_KEY "dev-mode-key"

int main() {
    if (DEBUG) {
        printf("Debugging enabled.\n");
    } else {
        printf("Debugging disabled.\n");
    }

    printf("API key: %s\n", API_KEY);

    return (0);
}