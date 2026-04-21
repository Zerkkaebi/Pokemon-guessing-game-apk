package com.firebase.jurolan_pokemon;

public class Pokemon {
    private String name;
    private Sprites sprites;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Sprites getSprites() {
        return sprites;
    }

    public void setSprites(Sprites sprites) {
        this.sprites = sprites;
    }

    public static class Sprites {
        private String front_default;
        private Other other;

        public String getFront_default() {
            return front_default;
        }

        public void setFront_default(String front_default) {
            this.front_default = front_default;
        }

        public Other getOther() {
            return other;
        }

        public void setOther(Other other) {
            this.other = other;
        }

        public static class Other {
            private OfficialArtwork official_artwork;

            public OfficialArtwork getOfficial_artwork() {
                return official_artwork;
            }

            public void setOfficial_artwork(OfficialArtwork official_artwork) {
                this.official_artwork = official_artwork;
            }

            public static class OfficialArtwork {
                private String front_default;

                public String getFront_default() {
                    return front_default;
                }

                public void setFront_default(String front_default) {
                    this.front_default = front_default;
                }
            }
        }
    }
}