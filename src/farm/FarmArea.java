package farm;
public class FarmArea {
    private String id;
    private String name;
    private TerrainType terrainType;

    public FarmArea() {
    }

    public FarmArea(String id, String name, TerrainType terrainType) {
        this.id = id;
        this.name = name;
        this.terrainType = terrainType;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public TerrainType getTerrainType() {
        return terrainType;
    }

    public void setTerrainType(TerrainType terrainType) {
        this.terrainType = terrainType;
    }
}
