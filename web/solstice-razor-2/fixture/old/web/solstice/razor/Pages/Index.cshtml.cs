using Microsoft.AspNetCore.Mvc.RazorPages;
using SolsticeRazor.Models;
using SolsticeRazor.Services;

namespace SolsticeRazor.Pages;

public sealed class IndexModel : PageModel
{
    private readonly IAlmanacService _almanac;

    public IndexModel(IAlmanacService almanac) => _almanac = almanac;

    public IReadOnlyList<Station> Stations { get; private set; } = [];

    public void OnGet()
    {
        Stations = _almanac.GetStations();
    }
}
