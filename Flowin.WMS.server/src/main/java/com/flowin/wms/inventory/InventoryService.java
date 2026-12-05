package com.flowin.wms.inventory;

import com.flowin.wms.area.Area;
import com.flowin.wms.area.AreaService;
import com.flowin.wms.bin.Bin;
import com.flowin.wms.bin.BinDto;
import com.flowin.wms.bin.BinService;
import com.flowin.wms.cataloguesku.CatalogueSku;
import com.flowin.wms.cataloguesku.CatalogueSkuMapper;
import com.flowin.wms.cataloguesku.CatalogueSkuService;
import com.flowin.wms.exception.EntityNotFoundException;
import com.flowin.wms.exception.InvalidArgumentException;
import com.flowin.wms.exception.NeededEntityDisabledException;
import com.flowin.wms.exception.NotEnoughSpaceException;
import com.flowin.wms.location.Location;
import com.flowin.wms.location.LocationMapper;
import com.flowin.wms.location.LocationService;
import com.flowin.wms.storageplace.StoragePlaceService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.Console;
import java.util.List;

@Service
@Transactional
public class InventoryService {
    private final BalanceRepository balanceRepository;
    private final LocationBalanceRepository locationBalanceRepository;
    private final BinService binService;
    private final AreaService areaService;
    private final LocationService locationService;
    private final CatalogueSkuService catalogueSkuService;

    private final StoragePlaceService storagePlaceService;

    private final InventoryMapper mapper;
    private final LocationMapper locationMapper;
    private final CatalogueSkuMapper catalogueSkuMapper;

    public InventoryService(BalanceRepository balRepo, LocationBalanceRepository lbRepo,
                            InventoryMapper iMap, BinService binS, StoragePlaceService sps,
                            AreaService as, LocationService ls, CatalogueSkuService css, LocationMapper locationMapper, CatalogueSkuMapper catalogueSkuMapper)
    {
        balanceRepository = balRepo;
        locationBalanceRepository = lbRepo;
        mapper = iMap;
        binService = binS;
        storagePlaceService = sps;
        areaService = as;
        locationService = ls;
        catalogueSkuService = css;
        this.locationMapper = locationMapper;
        this.catalogueSkuMapper = catalogueSkuMapper;
    }

    public List<InventoryDto.InventoryResponse> getInventory()
    {
        return balanceRepository.findAll().stream().map(mapper::balanceToInventoryResponse).toList();
    }

    public Balance getInventoryOfSkuByIdEntity(Integer skuId)
    {
        if (skuId == null || skuId < 1)
            throw new InvalidArgumentException(
                    "ERROR: SkuId was null or less than 1.",
                    "ARGUMENT: SkuId",
                    "PLACED: InventoryService::getInventoryOfSkyByIdEntity"
            );

        var response = balanceRepository.findById(skuId);

        if (response.isEmpty())
            throw new EntityNotFoundException(
                    String.format("ERROR: SkuBalance for sku with id %d not found", skuId),
                    String.format("ENTITY: Balance of sku with id %d", skuId),
                    "PLACED: InventoryService::getInventoryOfSkyByIdEntity"
            );

        return response.get();
    }

    public InventoryDto.InventoryResponse getInventoryOfSkuById(Integer skuId)
    {
        return mapper.balanceToInventoryResponse(getInventoryOfSkuByIdEntity(skuId));
    }

    public List<InventoryDto.LocationInventoryResponse> getBinBalance(Integer binId)
    {
        if (binId == null || binId < 1)
            throw new InvalidArgumentException(
                    "ERROR: binId was null or less than 1.",
                    "ARGUMENT: binId",
                    "PLACED: InventoryService::getBinBalance"
            );

        binService.isBinExists(binId);

        return locationBalanceRepository.getLocationInventory(binId).stream().map(mapper::locationBalanceToInventoryResponse).toList();
//        return locationBalanceRepository.getBinInventory(binId);
    }

    public List<InventoryDto.LocationInventoryResponse> getAreaBalance(Integer areaId)
    {
        if (areaId == null || areaId < 1)
            throw new InvalidArgumentException(
                    "ERROR: areaId was null or less than 1.",
                    "ARGUMENT: areaId",
                    "PLACED: InventoryService::getAreaBalance"
            );

        areaService.isAreaExists(areaId);

        return locationBalanceRepository.getLocationInventory(areaId).stream().map(mapper::locationBalanceToInventoryResponse).toList();
//        return locationBalanceRepository.getBinInventory(binId);
    }

    @Transactional
    public InventoryDto.LocationInventoryResponse addSkuToBin(Integer binId, InventoryDto.InventoryRequest request)
    {
        if (binId == null || binId < 1)
            throw new InvalidArgumentException(
                    "ERROR: binId was null or less than 1.",
                    "ARGUMENT: binId",
                    "PLACED: InventoryService::addSkuToBin"
            );

        if (request == null)
            throw new InvalidArgumentException(
                    "ERROR: Request was null.",
                    "ARGUMENT: Request",
                    "PLACED: InventoryService::addSkuToBin"
            );

        CatalogueSku sku = catalogueSkuService.getSkuById(request.skuId());
        Integer neededCount = request.count();
        Integer neededWeight = sku.getWeight()*neededCount;
        Integer neededVolume = sku.getVolume()*neededCount;

        if (!sku.getIsActive())
            throw new NeededEntityDisabledException(
                    "ERROR: Request`s Sku is deactivated",
                    String.format("ENTITY: Sku with code %d", request.skuId()),
                    "PLACED: InventoryService::addSkuToBin"
            ) ;

        Bin bin = binService.getBinByIdEntity(binId);

        if (!bin.getStoragePlace().getIsActive())
            throw new NeededEntityDisabledException(
                    String.format("ERROR: Bin`s storage place with id %d is deactivated", binId),
                    String.format("ENTITY: Storage place with id %d", binId),
                    "PLACED: InventoryService::addSkuToBin"
            );

        // TODO BEFORE ADDING SKUS TO BIN HAVE TO CHECK IF THERE AREN'T ANY TASK
        // ADDING SKUS TO THAT BIN

        if (bin.getMaxVolume() - bin.getOccupiedVolume() < neededVolume)
            throw new NotEnoughSpaceException(
                    String.format("ERROR: Not enough free available volume in bin with id %d", binId),
                    String.format("NOTENOUGHIN: Bin with id %d", binId),
                    "PLACED: InventoryService::addSkuToBin"
            );

        if (bin.getMaxCount() - bin.getOccupiedCount() < neededCount)
            throw new NotEnoughSpaceException(
                    String.format("ERROR: Not enough free available count in bin with id %d", binId),
                    String.format("NOTENOUGHIN: Bin with id %d", binId),
                    "PLACED: InventoryService::addSkuToBin"
            );

        if (bin.getMaxWeight() - bin.getOccupiedWeight() < neededWeight)
            throw new NotEnoughSpaceException(
                    String.format("ERROR: Not enough free available weight in bin with id %d", binId),
                    String.format("NOTENOUGHIN: Bin with id %d", binId),
                    "PLACED: InventoryService::addSkuToBin"
            );

        if (balanceRepository.existsById(request.skuId()))
        {
            Balance itemBalance = balanceRepository.getBySkuId(sku.getSkuCode());
            itemBalance.increaseCount(neededCount);
        }
        else
        {
            Balance itemBalance = new Balance(sku, 0, neededCount);
            balanceRepository.save(itemBalance);
        }

        LocationBalanceId lbId = new LocationBalanceId(binId, request.skuId());
        if (locationBalanceRepository.existsByLocationBalanceId(lbId))
        {
            LocationBalance locationBalance = locationBalanceRepository.getByLocationBalanceId(lbId);
            locationBalance.increaseCount(neededCount);
        }
        else
        {
            Location location = locationService.getLocationByIdEntity(binId);
            LocationBalance locationBalance = new LocationBalance(
                    new LocationBalanceId(binId, sku.getSkuCode()),
                    location, sku, 0, neededCount);

            locationBalanceRepository.save(locationBalance);
        }


        bin.increaseOccupiedCount(neededCount);
        bin.increaseOccupiedVolume(neededVolume);
        bin.increaseOccupiedWeight(neededWeight);


        // TODO ADD INTO EVERY HISTORY TABLE THIS UPDATE
        return mapper.locationBalanceToInventoryResponse(locationBalanceRepository.getByLocationBalanceId(
                new LocationBalanceId(binId, sku.getSkuCode())));
    }

    @Transactional
    public InventoryDto.LocationInventoryResponse addSkuToArea(Integer areaId, InventoryDto.InventoryRequest request)
    {
        if (areaId == null || areaId < 1)
            throw new InvalidArgumentException(
                    "ERROR: binId was null or less than 1.",
                    "ARGUMENT: binId",
                    "PLACED: InventoryService::addSkuToArea"
            );

        if (request == null)
            throw new InvalidArgumentException(
                    "ERROR: Request was null.",
                    "ARGUMENT: Request",
                    "PLACED: InventoryService::addSkuToArea"
            );

        CatalogueSku sku = catalogueSkuService.getSkuById(request.skuId());

        if (!sku.getIsActive())
            throw new NeededEntityDisabledException(
                    "ERROR: Request`s Sku is deactivated",
                    String.format("ENTITY: Sku with code %d", request.skuId()),
                    "PLACED: InventoryService::addSkuToArea"
            ) ;

        if (!areaService.isAreaExists(areaId))
            throw new EntityNotFoundException(
                    "ERROR: Area doesn't exist",
                    String.format("ENTITY: Area with id %d.", areaId),
                    "PLACED: InventoryService::addSkuToArea"
            );

        if (!storagePlaceService.getStoragePlaceById(areaId).isActive())
            throw new NeededEntityDisabledException(
                    String.format("ERROR: Area`s storage place with id %d is deactivated", areaId),
                    String.format("ENTITY: Storage place with id %d", areaId),
                    "PLACED: InventoryService::addSkuToArea"
            );

        if (balanceRepository.existsById(sku.getSkuCode()))
        {
            Balance balance = balanceRepository.getBySkuId(sku.getSkuCode());
            balance.increaseCount(request.count());
        }
        else
        {
            Balance balance = new Balance(sku, 0, request.count());
            balanceRepository.save(balance);
        }

        LocationBalanceId locationBalanceId = new LocationBalanceId(areaId, request.skuId());
        LocationBalance locationBalance;
        if (locationBalanceRepository.existsByLocationBalanceId(locationBalanceId))
        {
            locationBalance = locationBalanceRepository.getByLocationBalanceId(locationBalanceId);
            locationBalance.increaseCount(request.count());
        }
        else
        {
            Location location = locationService.getLocationByIdEntity(areaId);
            locationBalance = new LocationBalance(locationBalanceId, location,
                    sku, 0, request.count());
            locationBalanceRepository.save(locationBalance);
        }

        return mapper.locationBalanceToInventoryResponse(locationBalance);
    }
}
